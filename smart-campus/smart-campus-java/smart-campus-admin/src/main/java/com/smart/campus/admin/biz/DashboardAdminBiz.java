package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.vo.DashboardCourseVO;
import com.smart.campus.admin.entity.vo.DashboardDailyVO;
import com.smart.campus.admin.entity.vo.DashboardNoticeVO;
import com.smart.campus.admin.entity.vo.DashboardVO;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.SysNotice;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.CourseInfoQuery;
import com.smart.campus.entity.query.ExamInfoQuery;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.query.ResourceInfoQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.query.SysNoticeQuery;
import com.smart.campus.entity.query.TeacherQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.ExamInfoService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.ResourceInfoService;
import com.smart.campus.service.StudentLearnLogService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysNoticeService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.service.TeacherService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端数据看板业务编排
 * 汇总基础数据 / 教学业务统计、近 7 天学习活跃度、待办事项、最近课程动态与最新公告。
 */
@Service
public class DashboardAdminBiz {

    /**
     * 统计时区（与业务日期口径一致）
     */
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 近 N 天趋势的天数
     */
    private static final int RECENT_DAYS = 7;

    /**
     * 看板列表展示条数
     */
    private static final int LIST_LIMIT = 5;

    /**
     * 课程类型：必修
     */
    private static final int COURSE_TYPE_REQUIRED = 1;

    /**
     * 课程类型：选修
     */
    private static final int COURSE_TYPE_ELECTIVE = 2;

    /**
     * 课程录制状态：录制中
     */
    private static final int RECORD_STATUS_RECORDING = 0;

    /**
     * 通用状态：启用 / 正常
     */
    private static final int STATUS_ENABLED = 1;

    /**
     * 资源节点类型：文件
     */
    private static final int NODE_TYPE_FILE = 2;

    /**
     * 资源状态：上传成功
     */
    private static final int RESOURCE_STATUS_SUCCESS = 3;

    /**
     * 资源类型：视频 / 文档
     */
    private static final int RESOURCE_TYPE_VIDEO = 1;
    private static final int RESOURCE_TYPE_DOC = 3;

    /**
     * 提交类型：考试 / 课后习题
     */
    private static final int SUBMIT_TYPE_EXAM = 1;
    private static final int SUBMIT_TYPE_HOMEWORK = 2;

    /**
     * 提交状态：已提交待批阅
     */
    private static final int SUBMIT_STATUS_PENDING = 1;

    /**
     * 公告状态：未发布
     */
    private static final int NOTICE_STATUS_UNPUBLISHED = 0;

    @Resource
    private StudentService studentService;

    @Resource
    private TeacherService teacherService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private CourseChapterService courseChapterService;

    @Resource
    private CourseLessonService courseLessonService;

    @Resource
    private ResourceInfoService resourceInfoService;

    @Resource
    private ExamInfoService examInfoService;

    @Resource
    private PaperSubmitService paperSubmitService;

    @Resource
    private SysNoticeService sysNoticeService;

    @Resource
    private StudentLearnLogService studentLearnLogService;

    @Resource
    private SysUserService sysUserService;

    /**
     * 获取数据看板聚合数据
     */
    public DashboardVO getDashboardData() {
        LocalDate today = LocalDate.now(ZONE_ID);
        String todayStr = today.format(DATE_FORMATTER);
        LocalDate monthStart = today.with(TemporalAdjusters.firstDayOfMonth());
        String monthStartStr = monthStart.format(DATE_FORMATTER);

        DashboardVO vo = new DashboardVO();

        // ---------- 基础数据统计 ----------
        StudentQuery studentQuery = new StudentQuery();
        vo.setStudentCount(studentService.findCountByParam(studentQuery));
        StudentQuery studentMonthQuery = new StudentQuery();
        studentMonthQuery.setCreateTimeStart(monthStartStr);
        vo.setStudentMonthAdd(studentService.findCountByParam(studentMonthQuery));

        vo.setTeacherCount(teacherService.findCountByParam(new TeacherQuery()));
        TeacherQuery teacherMonthQuery = new TeacherQuery();
        teacherMonthQuery.setCreateTimeStart(monthStartStr);
        vo.setTeacherMonthAdd(teacherService.findCountByParam(teacherMonthQuery));

        vo.setClassCount(classInfoService.findCountByParam(new ClassInfoQuery()));

        // ---------- 课程统计 ----------
        vo.setCourseCount(courseInfoService.findCountByParam(new CourseInfoQuery()));
        CourseInfoQuery requiredQuery = new CourseInfoQuery();
        requiredQuery.setCourseType(COURSE_TYPE_REQUIRED);
        vo.setRequiredCourseCount(courseInfoService.findCountByParam(requiredQuery));
        CourseInfoQuery electiveQuery = new CourseInfoQuery();
        electiveQuery.setCourseType(COURSE_TYPE_ELECTIVE);
        vo.setElectiveCourseCount(courseInfoService.findCountByParam(electiveQuery));
        CourseInfoQuery courseMonthQuery = new CourseInfoQuery();
        courseMonthQuery.setCreateTimeStart(monthStartStr);
        vo.setCourseMonthAdd(courseInfoService.findCountByParam(courseMonthQuery));

        // ---------- 资源统计（仅统计上传成功的文件节点） ----------
        ResourceInfoQuery resourceQuery = new ResourceInfoQuery();
        resourceQuery.setNodeType(NODE_TYPE_FILE);
        resourceQuery.setStatus(RESOURCE_STATUS_SUCCESS);
        vo.setResourceCount(resourceInfoService.findCountByParam(resourceQuery));
        ResourceInfoQuery videoQuery = new ResourceInfoQuery();
        videoQuery.setNodeType(NODE_TYPE_FILE);
        videoQuery.setStatus(RESOURCE_STATUS_SUCCESS);
        videoQuery.setResourceType(RESOURCE_TYPE_VIDEO);
        vo.setVideoResourceCount(resourceInfoService.findCountByParam(videoQuery));
        ResourceInfoQuery docQuery = new ResourceInfoQuery();
        docQuery.setNodeType(NODE_TYPE_FILE);
        docQuery.setStatus(RESOURCE_STATUS_SUCCESS);
        docQuery.setResourceType(RESOURCE_TYPE_DOC);
        vo.setDocResourceCount(resourceInfoService.findCountByParam(docQuery));

        // ---------- 考试统计 ----------
        vo.setExamCount(examInfoService.findCountByParam(new ExamInfoQuery()));
        ExamInfoQuery ongoingQuery = new ExamInfoQuery();
        ongoingQuery.setStatus(STATUS_ENABLED);
        ongoingQuery.setStartTimeEnd(todayStr);
        ongoingQuery.setEndTimeStart(todayStr);
        vo.setOngoingExamCount(examInfoService.findCountByParam(ongoingQuery));

        // ---------- 待办事项 ----------
        PaperSubmitQuery homeworkQuery = new PaperSubmitQuery();
        homeworkQuery.setSubmitType(SUBMIT_TYPE_HOMEWORK);
        homeworkQuery.setStatus(SUBMIT_STATUS_PENDING);
        vo.setPendingHomeworkCount(paperSubmitService.findCountByParam(homeworkQuery));
        PaperSubmitQuery examSubmitQuery = new PaperSubmitQuery();
        examSubmitQuery.setSubmitType(SUBMIT_TYPE_EXAM);
        examSubmitQuery.setStatus(SUBMIT_STATUS_PENDING);
        vo.setPendingExamSubmitCount(paperSubmitService.findCountByParam(examSubmitQuery));
        SysNoticeQuery unpublishedQuery = new SysNoticeQuery();
        unpublishedQuery.setStatus(NOTICE_STATUS_UNPUBLISHED);
        vo.setUnpublishedNoticeCount(sysNoticeService.findCountByParam(unpublishedQuery));
        CourseInfoQuery recordingQuery = new CourseInfoQuery();
        recordingQuery.setRecordStatus(RECORD_STATUS_RECORDING);
        recordingQuery.setStatus(STATUS_ENABLED);
        vo.setRecordingCourseCount(courseInfoService.findCountByParam(recordingQuery));

        // ---------- 近 7 天学习活跃度 ----------
        LocalDate startDate = today.minusDays(RECENT_DAYS - 1L);
        Map<String, Integer> dailyMap = new HashMap<>();
        for (Map<String, Object> row : studentLearnLogService.findDailyLearnCount(startDate.format(DATE_FORMATTER))) {
            String learnDate = row.get("learnDate") == null ? null : String.valueOf(row.get("learnDate"));
            if (learnDate != null && !learnDate.isEmpty()) {
                Object total = row.get("total");
                dailyMap.put(learnDate, total instanceof Number ? ((Number) total).intValue() : 0);
            }
        }
        List<DashboardDailyVO> weekLearnList = new ArrayList<>(RECENT_DAYS);
        for (int i = 0; i < RECENT_DAYS; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(DATE_FORMATTER);
            weekLearnList.add(new DashboardDailyVO(dateStr, dailyMap.getOrDefault(dateStr, 0)));
        }
        vo.setWeekLearnList(weekLearnList);
        vo.setTodayLearnCount(dailyMap.getOrDefault(todayStr, 0));

        // ---------- 最近课程动态 ----------
        vo.setRecentCourses(loadRecentCourses());

        // ---------- 最新公告 ----------
        vo.setLatestNotices(loadLatestNotices());

        return vo;
    }

    /**
     * 最近课程动态：按更新时间倒序取前 5 条，批量补全教师姓名、章节数、课时数
     */
    private List<DashboardCourseVO> loadRecentCourses() {
        CourseInfoQuery query = new CourseInfoQuery();
        query.setOrderBy("update_time desc");
        query.setPageSize(LIST_LIMIT);
        PaginationResultVo<CourseInfo> page = courseInfoService.findListByPage(query);
        List<CourseInfo> list = page.getList();
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> courseIds = list.stream().map(CourseInfo::getCourseId).collect(Collectors.toList());
        Map<String, Integer> chapterCountMap = toCourseCountMap(courseChapterService.findCountGroupByCourseIds(courseIds));
        Map<String, Integer> lessonCountMap = toCourseCountMap(courseLessonService.findCountGroupByCourseIds(courseIds));
        Map<Long, String> teacherNameMap = loadUserNameMap(list.stream()
                .map(CourseInfo::getTeacherId).collect(Collectors.toList()));

        List<DashboardCourseVO> voList = new ArrayList<>(list.size());
        for (CourseInfo po : list) {
            DashboardCourseVO vo = new DashboardCourseVO();
            vo.setCourseId(po.getCourseId());
            vo.setCourseName(po.getCourseName());
            vo.setCourseType(po.getCourseType());
            vo.setTeacherName(teacherNameMap.get(po.getTeacherId()));
            vo.setChapterCount(chapterCountMap.getOrDefault(po.getCourseId(), 0));
            vo.setLessonCount(lessonCountMap.getOrDefault(po.getCourseId(), 0));
            vo.setStatus(po.getStatus());
            vo.setUpdateTime(po.getUpdateTime());
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 最新公告：按创建时间倒序取前 5 条，批量补全发布人姓名
     */
    private List<DashboardNoticeVO> loadLatestNotices() {
        SysNoticeQuery query = new SysNoticeQuery();
        query.setOrderBy("create_time desc");
        query.setPageSize(LIST_LIMIT);
        PaginationResultVo<SysNotice> page = sysNoticeService.findListByPage(query);
        List<SysNotice> list = page.getList();
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, String> publisherNameMap = loadUserNameMap(list.stream()
                .map(SysNotice::getPublisherId).collect(Collectors.toList()));

        List<DashboardNoticeVO> voList = new ArrayList<>(list.size());
        for (SysNotice po : list) {
            DashboardNoticeVO vo = new DashboardNoticeVO();
            vo.setNoticeId(po.getNoticeId());
            vo.setNoticeTitle(po.getNoticeTitle());
            vo.setPublishScope(po.getPublishScope());
            vo.setStatus(po.getStatus());
            vo.setPublishTime(po.getPublishTime());
            vo.setCreateTime(po.getCreateTime());
            vo.setPublisherName(publisherNameMap.get(po.getPublisherId()));
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 批量查询用户姓名（userId → realName）
     */
    private Map<Long, String> loadUserNameMap(List<Long> userIds) {
        Map<Long, String> map = new HashMap<>();
        Set<Long> distinctIds = userIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(distinctIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    /**
     * 分组统计结果 List<Map> 转为 courseId → count 映射
     */
    private Map<String, Integer> toCourseCountMap(List<Map<String, Object>> rows) {
        Map<String, Integer> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object courseId = row.get("courseId");
            Object total = row.get("total");
            if (courseId != null && total instanceof Number) {
                map.put(String.valueOf(courseId), ((Number) total).intValue());
            }
        }
        return map;
    }
}
