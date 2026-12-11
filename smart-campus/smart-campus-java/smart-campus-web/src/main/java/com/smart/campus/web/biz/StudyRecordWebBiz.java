package com.smart.campus.web.biz;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.StudentService;
import com.smart.campus.utils.RedisUtils;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.StudyReportMessage;
import com.smart.campus.web.entity.dto.StudyReportWebDTO;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学生学习记录上报业务编排
 * 上报先写入 Redis 队列缓冲，避免高频率直接写库；由定时任务分批落库并汇总进度。
 * 上报数据必须落在当前学生班级内已开放的课程范围，课时 / 资源需匹配课程结构。
 */
@Service
public class StudyRecordWebBiz {

    private static final Logger log = LoggerFactory.getLogger(StudyRecordWebBiz.class);

    /**
     * 学习上报 Redis 队列 key（定时任务从此队列批量消费）
     */
    public static final String REPORT_QUEUE_KEY = "smart-campus:study:report:queue";

    /**
     * 课程状态：启用
     */
    private static final int COURSE_STATUS_ENABLED = 1;

    /**
     * 录制状态：录制完成
     */
    private static final int RECORD_STATUS_COMPLETED = 1;

    /**
     * 课时状态：启用
     */
    private static final int LESSON_STATUS_ENABLED = 1;

    /**
     * 学习类型 / 资源类型：视频
     */
    private static final int TYPE_VIDEO = 1;

    /**
     * 单次上报学习时长上限（秒），防止异常数据污染累计时长
     */
    private static final int MAX_DURATION_SECONDS = 600;

    /**
     * 队列积压告警阈值
     */
    private static final long QUEUE_WARN_SIZE = 200000L;

    @Resource
    private StudentService studentService;

    @Resource
    private CourseClassService courseClassService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private CourseLessonService courseLessonService;

    @Resource
    private CourseResourceService courseResourceService;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private ObjectMapper objectMapper;

    /**
     * 接收学习上报：校验归属 → 规范化数据 → 写入 Redis 队列
     */
    public void report(StudyReportWebDTO dto, String ip) throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级");
        }

        Set<String> allowedCourseIds = loadAllowedCourseIds(student.getClassId());
        if (!allowedCourseIds.contains(dto.getCourseId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权上报该课程的学习记录");
        }

        String lessonId = StringUtils.hasText(dto.getLessonId()) ? dto.getLessonId() : null;
        if (lessonId != null) {
            CourseLesson lesson = courseLessonService.getByLessonId(lessonId);
            if (lesson == null || !dto.getCourseId().equals(lesson.getCourseId())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课时不存在或不属于该课程");
            }
            if (lesson.getStatus() != null && lesson.getStatus() != LESSON_STATUS_ENABLED) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课时已停用，暂无法学习");
            }
        }

        String resourceId = StringUtils.hasText(dto.getResourceId()) ? dto.getResourceId() : null;
        if (resourceId != null) {
            validateResourceMounted(dto.getCourseId(), lessonId, resourceId, dto.getLearnType());
        }

        // 规范化：时长封顶、播放位置限制在视频范围内、进度按时长计算
        int duration = clamp(dto.getDuration(), 0, MAX_DURATION_SECONDS);
        int videoDuration = Math.max(0, nvl(dto.getVideoDuration()));
        int endPosition = Math.max(0, nvl(dto.getEndPosition()));
        if (videoDuration > 0) {
            endPosition = Math.min(endPosition, videoDuration);
        }
        int startPosition = Math.min(Math.max(0, nvl(dto.getStartPosition())), endPosition);
        int progress = videoDuration > 0
                ? (int) Math.round(endPosition * 100.0 / videoDuration)
                : nvl(dto.getProgress());
        progress = clamp(progress, 0, 100);

        long now = System.currentTimeMillis();
        StudyReportMessage message = new StudyReportMessage();
        message.setStudentId(userId);
        message.setCourseId(dto.getCourseId());
        message.setLessonId(lessonId);
        message.setResourceId(resourceId);
        message.setLearnType(dto.getLearnType());
        message.setDuration(duration);
        message.setStartPosition(startPosition);
        message.setEndPosition(endPosition);
        message.setVideoDuration(videoDuration);
        message.setProgress(progress);
        message.setStartTimeMillis(now - duration * 1000L);
        message.setEndTimeMillis(now);
        message.setIp(ip);

        String payload;
        try {
            payload = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "学习记录上报失败");
        }
        Long queueSize = redisUtils.rightPush(REPORT_QUEUE_KEY, payload);
        if (queueSize != null && queueSize > QUEUE_WARN_SIZE) {
            log.warn("学习上报队列积压 {} 条，请检查定时落库任务是否正常", queueSize);
        }
    }

    /**
     * 当前班级可学习的课程ID集合（启用 + 录制完成）
     */
    private Set<String> loadAllowedCourseIds(Long classId) {
        CourseClassQuery query = new CourseClassQuery();
        query.setClassId(classId);
        List<String> classCourseIds = courseClassService.findListByParam(query).stream()
                .map(CourseClass::getCourseId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        if (classCourseIds.isEmpty()) {
            return java.util.Collections.emptySet();
        }
        return courseInfoService.findListByCourseIds(classCourseIds).stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == COURSE_STATUS_ENABLED)
                .filter(item -> item.getRecordStatus() != null
                        && item.getRecordStatus() == RECORD_STATUS_COMPLETED)
                .map(CourseInfo::getCourseId)
                .collect(Collectors.toSet());
    }

    /**
     * 校验上报资源挂载在对应课程 / 课时下；视频学习需为视频资源
     */
    private void validateResourceMounted(String courseId, String lessonId, String resourceId, Integer learnType)
            throws BusinessException {
        CourseResourceQuery query = new CourseResourceQuery();
        query.setCourseId(courseId);
        query.setResourceId(resourceId);
        if (lessonId != null) {
            query.setLessonId(lessonId);
        }
        if (learnType != null && learnType == TYPE_VIDEO) {
            query.setResourceType(TYPE_VIDEO);
        }
        boolean mounted = !courseResourceService.findListByParam(query).isEmpty();
        if (!mounted) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "学习资源不属于该课程或课时");
        }
    }

    private static int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
