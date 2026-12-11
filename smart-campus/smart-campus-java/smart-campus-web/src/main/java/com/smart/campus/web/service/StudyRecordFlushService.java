package com.smart.campus.web.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.po.StudentLearnLog;
import com.smart.campus.entity.po.StudentLessonProgress;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.StudentCourseProgressService;
import com.smart.campus.service.StudentLearnLogService;
import com.smart.campus.service.StudentLessonProgressService;
import com.smart.campus.web.entity.dto.StudyReportMessage;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 学习上报落库服务
 * 将定时任务批量取出的上报消息在一个事务内落库：
 * 1）写入学习日志明细；
 * 2）按 (studentId, lessonId) 增量累加课时进度；
 * 3）按 (studentId, courseId) 重新聚合课程进度（已学完课时数 / 总课时数）。
 */
@Service
public class StudyRecordFlushService {

    private static final Logger log = LoggerFactory.getLogger(StudyRecordFlushService.class);

    /**
     * 进度上限
     */
    private static final BigDecimal FULL_PROGRESS = BigDecimal.valueOf(100);

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private StudentLearnLogService studentLearnLogService;

    @Resource
    private StudentLessonProgressService studentLessonProgressService;

    @Resource
    private StudentCourseProgressService studentCourseProgressService;

    @Resource
    private CourseLessonService courseLessonService;

    /**
     * 批量处理一批上报消息（事务边界）
     */
    @Transactional(rollbackFor = Exception.class)
    public void flush(List<String> rawItems) {
        List<StudyReportMessage> messages = parseMessages(rawItems);
        if (messages.isEmpty()) {
            return;
        }
        Date now = new Date();

        // 1. 学习日志明细
        List<StudentLearnLog> logs = new ArrayList<>(messages.size());
        for (StudyReportMessage message : messages) {
            logs.add(toLearnLog(message, now));
        }
        studentLearnLogService.addBatch(logs);

        // 2. 课时进度增量累加（按学生 + 课时聚合）
        Map<String, StudentLessonProgress> lessonMap = new LinkedHashMap<>();
        Map<String, long[]> pairStartMillis = new HashMap<>();
        Map<String, String> pairLatestLesson = new HashMap<>();
        Map<String, Long> pairLatestEndMillis = new HashMap<>();

        for (StudyReportMessage message : messages) {
            if (!StringUtils.hasText(message.getLessonId())) {
                continue;
            }
            int duration = nvl(message.getDuration());
            int progress = nvl(message.getProgress());
            int videoDuration = nvl(message.getVideoDuration());
            int endPosition = nvl(message.getEndPosition());
            long startMillis = message.getStartTimeMillis() == null ? now.getTime() : message.getStartTimeMillis();
            long endMillis = message.getEndTimeMillis() == null ? now.getTime() : message.getEndTimeMillis();

            String lessonKey = message.getStudentId() + "_" + message.getLessonId();
            StudentLessonProgress progressPo = lessonMap.get(lessonKey);
            if (progressPo == null) {
                progressPo = new StudentLessonProgress();
                progressPo.setStudentId(message.getStudentId());
                progressPo.setCourseId(message.getCourseId());
                progressPo.setLessonId(message.getLessonId());
                progressPo.setProgress(BigDecimal.ZERO);
                progressPo.setLearnSeconds(0);
                progressPo.setDuration(0);
                progressPo.setLastPosition(0);
                progressPo.setCompleted(0);
                progressPo.setStartTime(new Date(startMillis));
                progressPo.setLastStudyTime(new Date(endMillis));
                progressPo.setCreateTime(now);
                progressPo.setUpdateTime(now);
                lessonMap.put(lessonKey, progressPo);
            }
            progressPo.setLearnSeconds(progressPo.getLearnSeconds() + duration);
            if (progress > progressPo.getProgress().intValue()) {
                progressPo.setProgress(BigDecimal.valueOf(progress));
            }
            if (videoDuration > progressPo.getDuration()) {
                progressPo.setDuration(videoDuration);
            }
            if (endPosition > progressPo.getLastPosition()) {
                progressPo.setLastPosition(endPosition);
            }
            if (progress >= 100) {
                progressPo.setCompleted(1);
                if (progressPo.getFinishTime() == null) {
                    progressPo.setFinishTime(new Date(endMillis));
                }
            }
            Date lastStudy = new Date(endMillis);
            if (lastStudy.after(progressPo.getLastStudyTime())) {
                progressPo.setLastStudyTime(lastStudy);
            }

            // 课程维度：记录每对 (学生, 课程) 的起始时间、最近课时与最近学习时间
            String pairKey = message.getStudentId() + "_" + message.getCourseId();
            long[] startHolder = pairStartMillis.get(pairKey);
            if (startHolder == null) {
                pairStartMillis.put(pairKey, new long[]{startMillis});
            } else if (startMillis < startHolder[0]) {
                startHolder[0] = startMillis;
            }
            pairLatestLesson.put(pairKey, message.getLessonId());
            Long latestEnd = pairLatestEndMillis.get(pairKey);
            if (latestEnd == null || endMillis > latestEnd) {
                pairLatestEndMillis.put(pairKey, endMillis);
            }
        }
        if (!lessonMap.isEmpty()) {
            studentLessonProgressService.upsertIncrementBatch(new ArrayList<>(lessonMap.values()));
        }

        // 3. 课程进度重新聚合
        Set<String> pairKeys = new LinkedHashSet<>(pairStartMillis.keySet());
        if (pairKeys.isEmpty()) {
            return;
        }
        List<Map<String, Object>> pairs = new ArrayList<>(pairKeys.size());
        Set<String> courseIds = new LinkedHashSet<>();
        for (String pairKey : pairKeys) {
            int splitIndex = pairKey.indexOf('_');
            Long studentId = Long.valueOf(pairKey.substring(0, splitIndex));
            String courseId = pairKey.substring(splitIndex + 1);
            Map<String, Object> pair = new HashMap<>(4);
            pair.put("studentId", studentId);
            pair.put("courseId", courseId);
            pairs.add(pair);
            courseIds.add(courseId);
        }

        Map<String, int[]> aggregateMap = new HashMap<>();
        for (Map<String, Object> row : studentLessonProgressService.findAggregateByStudentCoursePairs(pairs)) {
            String key = toStringId(row.get("studentId")) + "_" + row.get("courseId");
            aggregateMap.put(key, new int[]{toInt(row.get("learnSeconds")), toInt(row.get("completedCount"))});
        }
        Map<String, Integer> totalLessonMap = toCountMap(
                courseLessonService.findCountGroupByCourseIds(new ArrayList<>(courseIds)));

        List<StudentCourseProgress> courseProgressList = new ArrayList<>(pairKeys.size());
        for (String pairKey : pairKeys) {
            int splitIndex = pairKey.indexOf('_');
            Long studentId = Long.valueOf(pairKey.substring(0, splitIndex));
            String courseId = pairKey.substring(splitIndex + 1);

            int[] aggregate = aggregateMap.getOrDefault(pairKey, new int[]{0, 0});
            int totalLessons = totalLessonMap.getOrDefault(courseId, 0);
            BigDecimal courseProgress = totalLessons > 0
                    ? BigDecimal.valueOf(aggregate[1] * 100.0 / totalLessons).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            if (courseProgress.compareTo(FULL_PROGRESS) > 0) {
                courseProgress = FULL_PROGRESS;
            }

            long startMillis = pairStartMillis.get(pairKey)[0];
            long latestEnd = pairLatestEndMillis.getOrDefault(pairKey, startMillis);

            StudentCourseProgress coursePo = new StudentCourseProgress();
            coursePo.setStudentId(studentId);
            coursePo.setCourseId(courseId);
            coursePo.setProgress(courseProgress);
            coursePo.setLearnSeconds(aggregate[0]);
            coursePo.setLastLessonId(pairLatestLesson.get(pairKey));
            coursePo.setStartTime(new Date(startMillis));
            coursePo.setLastStudyTime(new Date(latestEnd));
            coursePo.setFinishTime(courseProgress.compareTo(FULL_PROGRESS) >= 0 ? new Date(latestEnd) : null);
            coursePo.setCreateTime(now);
            coursePo.setUpdateTime(now);
            courseProgressList.add(coursePo);
        }
        if (!courseProgressList.isEmpty()) {
            studentCourseProgressService.upsertBatch(courseProgressList);
        }
    }

    private List<StudyReportMessage> parseMessages(List<String> rawItems) {
        List<StudyReportMessage> messages = new ArrayList<>();
        if (rawItems == null) {
            return messages;
        }
        for (String raw : rawItems) {
            try {
                StudyReportMessage message = objectMapper.readValue(raw, StudyReportMessage.class);
                if (message != null && message.getStudentId() != null
                        && StringUtils.hasText(message.getCourseId())) {
                    messages.add(message);
                }
            } catch (Exception e) {
                log.warn("学习上报消息解析失败，已丢弃: {}", raw, e);
            }
        }
        return messages;
    }

    private StudentLearnLog toLearnLog(StudyReportMessage message, Date now) {
        StudentLearnLog log = new StudentLearnLog();
        log.setStudentId(message.getStudentId());
        log.setCourseId(message.getCourseId());
        log.setLessonId(message.getLessonId());
        log.setResourceId(message.getResourceId());
        log.setLearnType(message.getLearnType());
        log.setStartTime(new Date(message.getStartTimeMillis() == null
                ? now.getTime() : message.getStartTimeMillis()));
        log.setEndTime(new Date(message.getEndTimeMillis() == null
                ? now.getTime() : message.getEndTimeMillis()));
        log.setDuration(message.getDuration());
        log.setStartPosition(message.getStartPosition());
        log.setEndPosition(message.getEndPosition());
        log.setIp(message.getIp());
        log.setCreateTime(now);
        return log;
    }

    private static int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private static int toInt(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private static String toStringId(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Map<String, Integer> toCountMap(List<Map<String, Object>> rows) {
        Map<String, Integer> map = new HashMap<>();
        if (rows == null) {
            return map;
        }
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
