package com.smart.campus.web.biz;

import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.ExamInfo;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.query.StudentCourseProgressQuery;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.ExamInfoService;
import com.smart.campus.service.PaperSubmitResultService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.StudentCourseProgressService;
import com.smart.campus.service.StudentLearnLogService;
import com.smart.campus.service.StudentService;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.vo.StudyAnalysisCourseWebVO;
import com.smart.campus.web.entity.vo.StudyAnalysisDailyWebVO;
import com.smart.campus.web.entity.vo.StudyAnalysisExamWebVO;
import com.smart.campus.web.entity.vo.StudyAnalysisLearnTypeWebVO;
import com.smart.campus.web.entity.vo.StudyAnalysisWebVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学生端学习分析业务编排
 * 数据来源：课程学习进度表（累计时长 / 课程进度）、学习日志（近 7 天时长 / 学习偏好 / 连续学习天数）、
 * 考试提交与批阅结果（考试成绩）。全部基于当前登录学生的真实学习数据聚合。
 */
@Service
public class StudyAnalysisWebBiz {

    /**
     * 课程状态：启用
     */
    private static final int COURSE_STATUS_ENABLED = 1;

    /**
     * 录制状态：录制完成
     */
    private static final int RECORD_STATUS_COMPLETED = 1;

    /**
     * 提交类型：考试
     */
    private static final int SUBMIT_TYPE_EXAM = 1;

    /**
     * 提交状态：批阅完成
     */
    private static final int SUBMIT_STATUS_FINISHED = 2;

    /**
     * 学习类型：1视频 2课件 3课后习题 4其他
     */
    private static final int LEARN_TYPE_VIDEO = 1;
    private static final int LEARN_TYPE_DOC = 2;
    private static final int LEARN_TYPE_QUESTION = 3;
    private static final int LEARN_TYPE_OTHER = 4;

    /**
     * 近 7 天学习趋势统计天数
     */
    private static final int RECENT_DAYS = 7;

    /**
     * 满进度
     */
    private static final BigDecimal FULL_PROGRESS = BigDecimal.valueOf(100);

    /**
     * 每天学习时长图表保留 1 位小数
     */
    private static final int SCALE_HOURS = 1;

    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] WEEKDAY_LABELS = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Resource
    private StudentService studentService;

    @Resource
    private CourseClassService courseClassService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private StudentCourseProgressService studentCourseProgressService;

    @Resource
    private StudentLearnLogService studentLearnLogService;

    @Resource
    private PaperSubmitService paperSubmitService;

    @Resource
    private PaperSubmitResultService paperSubmitResultService;

    @Resource
    private ExamInfoService examInfoService;

    /**
     * 学习分析数据：概览指标 + 近 7 天趋势 + 课程进度 + 考试成绩 + 学习偏好
     */
    public StudyAnalysisWebVO getStudyAnalysis() {
        Long userId = StudentLoginContext.getUserId();
        StudyAnalysisWebVO vo = new StudyAnalysisWebVO();

        // 1. 课程学习进度（当前班级已开放课程 + 历史进度课程）
        List<StudentCourseProgress> progressList = loadCourseProgressList(userId);
        Map<String, StudentCourseProgress> progressMap = progressList.stream()
                .collect(Collectors.toMap(StudentCourseProgress::getCourseId, item -> item, (a, b) -> a));
        Map<String, CourseInfo> courseMap = loadCourseMap(userId, progressMap.keySet());
        List<StudyAnalysisCourseWebVO> courseProgressList = buildCourseProgressList(progressMap, courseMap);
        vo.setCourseProgressList(courseProgressList);
        vo.setCourseCount(courseProgressList.size());

        // 2. 学习概览指标
        fillOverviewStats(vo, progressList, courseProgressList);

        // 3. 近 7 天学习时长趋势
        fillWeekLearnData(vo, userId);

        // 4. 学习类型偏好分布
        fillLearnTypeDistribution(vo, userId);

        // 5. 考试成绩（已批阅完成的考试）
        fillExamScores(vo, userId, courseMap);
        return vo;
    }

    /**
     * 当前学生的课程进度列表（一次查询）
     */
    private List<StudentCourseProgress> loadCourseProgressList(Long studentId) {
        StudentCourseProgressQuery query = new StudentCourseProgressQuery();
        query.setStudentId(studentId);
        return studentCourseProgressService.findListByParam(query);
    }

    /**
     * 学习分析涉及的课程信息：当前班级已开放课程 + 有进度记录的课程，一次 IN 查询
     */
    private Map<String, CourseInfo> loadCourseMap(Long studentId, Set<String> progressCourseIds) {
        Set<String> courseIds = new LinkedHashSet<>();
        Student student = studentService.getByUserId(studentId);
        if (student != null && student.getClassId() != null) {
            CourseClassQuery query = new CourseClassQuery();
            query.setClassId(student.getClassId());
            List<String> classCourseIds = courseClassService.findListByParam(query).stream()
                    .map(CourseClass::getCourseId)
                    .filter(StringUtils::hasText)
                    .distinct()
                    .collect(Collectors.toList());
            if (!classCourseIds.isEmpty()) {
                courseInfoService.findListByCourseIds(classCourseIds).stream()
                        .filter(item -> item.getStatus() != null && item.getStatus() == COURSE_STATUS_ENABLED)
                        .filter(item -> item.getRecordStatus() != null
                                && item.getRecordStatus() == RECORD_STATUS_COMPLETED)
                        .forEach(item -> courseIds.add(item.getCourseId()));
            }
        }
        courseIds.addAll(progressCourseIds);

        Map<String, CourseInfo> courseMap = new LinkedHashMap<>();
        if (courseIds.isEmpty()) {
            return courseMap;
        }
        for (CourseInfo course : courseInfoService.findListByCourseIds(new ArrayList<>(courseIds))) {
            courseMap.put(course.getCourseId(), course);
        }
        return courseMap;
    }

    /**
     * 组装课程学习进度列表：未开始课程也会展示，按最近学习时间倒序、进度倒序
     */
    private List<StudyAnalysisCourseWebVO> buildCourseProgressList(Map<String, StudentCourseProgress> progressMap,
                                                                   Map<String, CourseInfo> courseMap) {
        List<StudyAnalysisCourseWebVO> list = new ArrayList<>();
        for (CourseInfo course : courseMap.values()) {
            StudentCourseProgress progress = progressMap.get(course.getCourseId());
            StudyAnalysisCourseWebVO item = new StudyAnalysisCourseWebVO();
            item.setCourseId(course.getCourseId());
            item.setCourseName(course.getCourseName());
            item.setProgress(roundProgress(progress == null ? null : progress.getProgress()));
            item.setLearnSeconds(nvl(progress == null ? null : progress.getLearnSeconds()));
            item.setLearnHours(calcLearnHours(item.getLearnSeconds()));
            item.setLastLessonId(progress == null ? null : progress.getLastLessonId());
            item.setStartTime(progress == null ? null : progress.getStartTime());
            item.setLastStudyTime(progress == null ? null : progress.getLastStudyTime());
            item.setFinishTime(progress == null ? null : progress.getFinishTime());
            list.add(item);
        }
        list.sort(Comparator
                .comparing(StudyAnalysisCourseWebVO::getLastStudyTime,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(StudyAnalysisCourseWebVO::getProgress,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(StudyAnalysisCourseWebVO::getCourseName,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        return list;
    }

    /**
     * 概览指标：累计时长、课程完成情况、首次开始时间、连续学习天数
     */
    private void fillOverviewStats(StudyAnalysisWebVO vo, List<StudentCourseProgress> progressList,
                                   List<StudyAnalysisCourseWebVO> courseProgressList) {
        int totalLearnSeconds = progressList.stream().mapToInt(item -> nvl(item.getLearnSeconds())).sum();
        vo.setTotalLearnSeconds(totalLearnSeconds);
        vo.setTotalLearnHours(calcLearnHours(totalLearnSeconds));
        vo.setCompletedCourseCount((int) courseProgressList.stream()
                .filter(item -> item.getProgress() != null && item.getProgress() >= 100)
                .count());
        vo.setStudyingCourseCount((int) courseProgressList.stream()
                .filter(item -> item.getProgress() != null && item.getProgress() > 0 && item.getProgress() < 100)
                .count());

        Date firstStudyTime = courseProgressList.stream()
                .map(StudyAnalysisCourseWebVO::getStartTime)
                .filter(item -> item != null)
                .min(Date::compareTo)
                .orElse(null);
        Date lastStudyTime = courseProgressList.stream()
                .map(StudyAnalysisCourseWebVO::getLastStudyTime)
                .filter(item -> item != null)
                .max(Date::compareTo)
                .orElse(null);
        vo.setFirstStudyTime(firstStudyTime);
        vo.setLastStudyTime(lastStudyTime);

        // 学习天数与连续学习天数：基于学习日志的日期集合
        List<String> learnDates = studentLearnLogService.findLearnDates(StudentLoginContext.getUserId());
        Set<String> dateSet = new HashSet<>(learnDates);
        vo.setTotalStudyDays(dateSet.size());
        vo.setContinuousDays(calcContinuousDays(dateSet));
    }

    /**
     * 连续学习天数：今天有学习则从今天往前连续计数，否则从昨天往前计数
     */
    private int calcContinuousDays(Set<String> dateSet) {
        if (dateSet.isEmpty()) {
            return 0;
        }
        LocalDate today = LocalDate.now(ZONE_ID);
        LocalDate cursor = dateSet.contains(today.format(DATE_FORMATTER)) ? today : today.minusDays(1);
        int days = 0;
        while (dateSet.contains(cursor.format(DATE_FORMATTER))) {
            days++;
            cursor = cursor.minusDays(1);
        }
        return days;
    }

    /**
     * 近 7 天每日学习时长（按日期升序补齐无学习记录的日期）
     */
    private void fillWeekLearnData(StudyAnalysisWebVO vo, Long userId) {
        LocalDate today = LocalDate.now(ZONE_ID);
        LocalDate startDate = today.minusDays(RECENT_DAYS - 1L);
        Map<String, Integer> dailyMap = new HashMap<>();
        for (Map<String, Object> row : studentLearnLogService.findDailyDuration(
                userId, startDate.format(DATE_FORMATTER))) {
            String learnDate = row.get("learnDate") == null ? null : String.valueOf(row.get("learnDate"));
            if (StringUtils.hasText(learnDate)) {
                dailyMap.put(learnDate, toInt(row.get("duration")));
            }
        }

        List<StudyAnalysisDailyWebVO> weekList = new ArrayList<>(RECENT_DAYS);
        int recentWeekSeconds = 0;
        for (int i = 0; i < RECENT_DAYS; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(DATE_FORMATTER);
            int seconds = dailyMap.getOrDefault(dateStr, 0);
            recentWeekSeconds += seconds;

            StudyAnalysisDailyWebVO daily = new StudyAnalysisDailyWebVO();
            daily.setDate(dateStr);
            daily.setWeekday(weekdayLabel(date.getDayOfWeek()));
            daily.setLearnSeconds(seconds);
            daily.setLearnHours(calcLearnHours(seconds));
            weekList.add(daily);
        }
        vo.setWeekLearnList(weekList);
        vo.setRecentWeekLearnHours(calcLearnHours(recentWeekSeconds));
    }

    /**
     * 学习类型偏好分布：按学习日志中的学习类型聚合时长并计算占比
     */
    private void fillLearnTypeDistribution(StudyAnalysisWebVO vo, Long userId) {
        List<Map<String, Object>> rows = studentLearnLogService.findLearnTypeDuration(userId);
        int totalSeconds = rows.stream().mapToInt(row -> toInt(row.get("duration"))).sum();

        List<StudyAnalysisLearnTypeWebVO> list = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            int seconds = toInt(row.get("duration"));
            if (seconds <= 0) {
                continue;
            }
            int learnType = toInt(row.get("learnType"));
            StudyAnalysisLearnTypeWebVO item = new StudyAnalysisLearnTypeWebVO();
            item.setLearnType(learnType);
            item.setTypeName(learnTypeName(learnType));
            item.setLearnSeconds(seconds);
            item.setLearnHours(calcLearnHours(seconds));
            item.setPercent(totalSeconds > 0 ? (int) Math.round(seconds * 100.0 / totalSeconds) : 0);
            list.add(item);
        }
        vo.setLearnTypeList(list);
    }

    /**
     * 考试成绩：仅统计已批阅完成的考试提交，按提交时间倒序
     */
    private void fillExamScores(StudyAnalysisWebVO vo, Long userId, Map<String, CourseInfo> courseMap) {
        PaperSubmitQuery query = new PaperSubmitQuery();
        query.setStudentId(userId);
        query.setSubmitType(SUBMIT_TYPE_EXAM);
        query.setStatus(SUBMIT_STATUS_FINISHED);
        List<PaperSubmit> submitList = paperSubmitService.findListByParam(query);

        List<String> submitIds = submitList.stream()
                .map(PaperSubmit::getSubmitId)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
        List<PaperSubmitResult> resultList = submitIds.isEmpty()
                ? new ArrayList<>()
                : paperSubmitResultService.findListBySubmitIds(submitIds);
        Map<String, PaperSubmitResult> resultMap = resultList.stream()
                .collect(Collectors.toMap(PaperSubmitResult::getSubmitId, item -> item, (a, b) -> a));

        List<String> examIds = submitList.stream()
                .map(PaperSubmit::getExamId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        List<ExamInfo> examList = examIds.isEmpty() ? new ArrayList<>() : examInfoService.findListByExamIds(examIds);
        Map<String, ExamInfo> examMap = examList.stream()
                .collect(Collectors.toMap(ExamInfo::getExamId, item -> item, (a, b) -> a));

        // 补齐考试所属课程名称（缺失课程一次 IN 查询）
        List<String> missingCourseIds = examList.stream()
                .map(ExamInfo::getCourseId)
                .filter(StringUtils::hasText)
                .filter(courseId -> !courseMap.containsKey(courseId))
                .distinct()
                .collect(Collectors.toList());
        if (!missingCourseIds.isEmpty()) {
            for (CourseInfo course : courseInfoService.findListByCourseIds(missingCourseIds)) {
                courseMap.put(course.getCourseId(), course);
            }
        }

        List<StudyAnalysisExamWebVO> examScoreList = new ArrayList<>();
        BigDecimal scoreSum = BigDecimal.ZERO;
        for (PaperSubmit submit : submitList) {
            if (!StringUtils.hasText(submit.getExamId())) {
                continue;
            }
            ExamInfo exam = examMap.get(submit.getExamId());
            PaperSubmitResult result = resultMap.get(submit.getSubmitId());
            if (exam == null || result == null) {
                continue;
            }
            StudyAnalysisExamWebVO item = new StudyAnalysisExamWebVO();
            item.setExamId(exam.getExamId());
            item.setExamName(exam.getExamName());
            item.setCourseId(exam.getCourseId());
            CourseInfo course = StringUtils.hasText(exam.getCourseId()) ? courseMap.get(exam.getCourseId()) : null;
            item.setCourseName(course == null ? null : course.getCourseName());
            item.setScore(result.getScore() == null ? BigDecimal.ZERO : result.getScore());
            item.setTotalScore(result.getTotalScore());
            item.setPassScore(result.getPassScore());
            item.setIsPass(result.getIsPass());
            item.setSubmitTime(submit.getSubmitTime());
            examScoreList.add(item);
            scoreSum = scoreSum.add(item.getScore());
        }
        examScoreList.sort(Comparator.comparing(StudyAnalysisExamWebVO::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())));

        BigDecimal avgExamScore = examScoreList.isEmpty()
                ? BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
                : scoreSum.divide(BigDecimal.valueOf(examScoreList.size()), 1, RoundingMode.HALF_UP);
        vo.setAvgExamScore(avgExamScore);
        vo.setExamScoreList(examScoreList);
    }

    private static String weekdayLabel(DayOfWeek dayOfWeek) {
        return WEEKDAY_LABELS[dayOfWeek.getValue() - 1];
    }

    private static String learnTypeName(int learnType) {
        if (learnType == LEARN_TYPE_VIDEO) {
            return "视频学习";
        }
        if (learnType == LEARN_TYPE_DOC) {
            return "文档阅读";
        }
        if (learnType == LEARN_TYPE_QUESTION) {
            return "在线练习";
        }
        if (learnType == LEARN_TYPE_OTHER) {
            return "其他学习";
        }
        return "其他学习";
    }

    /**
     * 学习时长换算为小时，保留 1 位小数
     */
    private static BigDecimal calcLearnHours(Integer learnSeconds) {
        if (learnSeconds == null || learnSeconds <= 0) {
            return BigDecimal.ZERO.setScale(SCALE_HOURS, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(learnSeconds)
                .divide(BigDecimal.valueOf(3600), SCALE_HOURS, RoundingMode.HALF_UP);
    }

    /**
     * 进度百分比四舍五入取整，并限制在 0-100
     */
    private static int roundProgress(BigDecimal progress) {
        if (progress == null) {
            return 0;
        }
        int value = progress.setScale(0, RoundingMode.HALF_UP).intValue();
        return Math.max(0, Math.min(100, value));
    }

    private static int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private static int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
