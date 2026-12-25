package com.smart.campus.web.biz;

import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.StudentStudyPlan;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.StudentStudyPlanQuery;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.StudentStudyPlanService;
import com.smart.campus.utils.DateUtils;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.StudyPlanAddWebDTO;
import com.smart.campus.web.entity.dto.StudyPlanUpdateCompletedWebDTO;
import com.smart.campus.web.entity.vo.StudyPlanChapterOptionWebVO;
import com.smart.campus.web.entity.vo.StudyPlanCourseOptionWebVO;
import com.smart.campus.web.entity.vo.StudyPlanWebVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 学生端学习计划业务编排
 * 学生按课程（可具体到章节）规划某天的学习时段；计划归属当前登录学生，
 * 可选课程范围与课程列表保持一致：当前班级 → course_class → 已启用且录制完成的课程。
 */
@Service
public class StudyPlanWebBiz {

    /**
     * 课程状态：启用
     */
    private static final int COURSE_STATUS_ENABLED = 1;

    /**
     * 录制状态：录制完成
     */
    private static final int RECORD_STATUS_COMPLETED = 1;

    /**
     * 优先级：高 / 普通 / 低
     */
    private static final int PRIORITY_HIGH = 1;
    private static final int PRIORITY_NORMAL = 2;
    private static final int PRIORITY_LOW = 3;

    /**
     * 完成状态：未完成 / 已完成
     */
    private static final int COMPLETED_NO = 0;
    private static final int COMPLETED_YES = 1;

    private static final String TIME_PATTERN = "HH:mm";

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";

    @Resource
    private StudentService studentService;

    @Resource
    private CourseClassService courseClassService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private CourseChapterService courseChapterService;

    @Resource
    private StudentStudyPlanService studentStudyPlanService;

    /**
     * 当前学生的学习计划列表（按日期、开始时间升序）
     */
    public List<StudyPlanWebVO> loadPlanList() {
        Long userId = StudentLoginContext.getUserId();
        StudentStudyPlanQuery query = new StudentStudyPlanQuery();
        query.setStudentId(userId);
        List<StudentStudyPlan> planList = studentStudyPlanService.findListByParam(query).stream()
                .sorted(Comparator
                        .comparing(StudentStudyPlan::getPlanDate, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(StudentStudyPlan::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        if (planList.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> courseIds = planList.stream()
                .map(StudentStudyPlan::getCourseId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        Map<String, CourseInfo> courseMap = courseInfoService.findListByCourseIds(courseIds).stream()
                .collect(Collectors.toMap(CourseInfo::getCourseId, item -> item, (a, b) -> a));
        List<String> chapterIds = planList.stream()
                .map(StudentStudyPlan::getChapterId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        List<String> planCourseIds = courseMap.keySet().stream().collect(Collectors.toList());
        Map<String, CourseChapter> chapterMap = new HashMap<>();
        if (!chapterIds.isEmpty()) {
            courseChapterService.findListByCourseIds(planCourseIds).stream()
                    .filter(item -> chapterIds.contains(item.getChapterId()))
                    .forEach(item -> chapterMap.put(item.getChapterId(), item));
        }

        List<StudyPlanWebVO> result = new ArrayList<>();
        for (StudentStudyPlan plan : planList) {
            CourseChapter chapter = plan.getChapterId() == null ? null : chapterMap.get(plan.getChapterId());
            result.add(convertPlan(plan, courseMap.get(plan.getCourseId()), chapter));
        }
        return result;
    }

    /**
     * 可添加计划的课程与章节选项（当前班级已开放的课程）
     */
    public List<StudyPlanCourseOptionWebVO> loadCourseOptions() {
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            return new ArrayList<>();
        }
        List<String> classCourseIds = loadClassCourseIds(student.getClassId());
        if (classCourseIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<CourseInfo> courseList = courseInfoService.findListByCourseIds(classCourseIds).stream()
                .filter(this::isCourseOpen)
                .sorted(Comparator
                        .comparing(CourseInfo::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(CourseInfo::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        if (courseList.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> courseIds = courseList.stream()
                .map(CourseInfo::getCourseId)
                .collect(Collectors.toList());
        Map<String, List<CourseChapter>> chapterGroup = courseChapterService.findListByCourseIds(courseIds).stream()
                .collect(Collectors.groupingBy(CourseChapter::getCourseId));

        List<StudyPlanCourseOptionWebVO> optionList = new ArrayList<>();
        for (CourseInfo course : courseList) {
            StudyPlanCourseOptionWebVO option = new StudyPlanCourseOptionWebVO();
            option.setCourseId(course.getCourseId());
            option.setCourseName(course.getCourseName());
            List<StudyPlanChapterOptionWebVO> chapters = chapterGroup
                    .getOrDefault(course.getCourseId(), new ArrayList<>()).stream()
                    .sorted(Comparator.comparing(CourseChapter::getSortOrder,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(this::convertChapterOption)
                    .collect(Collectors.toList());
            option.setChapters(chapters);
            optionList.add(option);
        }
        return optionList;
    }

    /**
     * 新增学习计划：校验课程归属、章节归属、日期时段合法性后落库
     */
    public StudyPlanWebVO addPlan(StudyPlanAddWebDTO dto) throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级");
        }

        List<String> classCourseIds = loadClassCourseIds(student.getClassId());
        CourseInfo course = classCourseIds.isEmpty()
                ? null
                : courseInfoService.findListByCourseIds(classCourseIds).stream()
                .filter(this::isCourseOpen)
                .filter(item -> item.getCourseId().equals(dto.getCourseId()))
                .findFirst()
                .orElse(null);
        if (course == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权为该课程添加学习计划");
        }

        CourseChapter chapter = null;
        if (StringUtils.hasText(dto.getChapterId())) {
            chapter = courseChapterService.getByChapterId(dto.getChapterId());
            if (chapter == null || !dto.getCourseId().equals(chapter.getCourseId())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "章节不存在或不属于该课程");
            }
        }

        Date planDate = DateUtils.parse(dto.getPlanDate(), DateTimePatternEnum.YYYY_MM_DD.getPattern());
        Date startTime = DateUtils.parse(dto.getPlanDate() + " " + dto.getStartTime(), DATE_TIME_PATTERN);
        Date endTime = DateUtils.parse(dto.getPlanDate() + " " + dto.getEndTime(), DATE_TIME_PATTERN);
        if (planDate == null || startTime == null || endTime == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "计划日期或学习时段格式不正确");
        }
        Date today = DateUtils.parse(DateUtils.format(new Date(), DateTimePatternEnum.YYYY_MM_DD.getPattern()),
                DateTimePatternEnum.YYYY_MM_DD.getPattern());
        if (today != null && planDate.before(today)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "计划日期不能早于今天");
        }
        if (!endTime.after(startTime)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "结束时间需晚于开始时间");
        }

        int priority = dto.getPriority() == null ? PRIORITY_NORMAL : dto.getPriority();
        if (priority < PRIORITY_HIGH || priority > PRIORITY_LOW) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "优先级不合法");
        }

        Date now = new Date();
        StudentStudyPlan plan = new StudentStudyPlan();
        plan.setStudentId(userId);
        plan.setCourseId(course.getCourseId());
        plan.setChapterId(chapter == null ? null : chapter.getChapterId());
        plan.setPlanDate(planDate);
        plan.setStartTime(startTime);
        plan.setEndTime(endTime);
        plan.setPriority(priority);
        plan.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
        plan.setCompleted(COMPLETED_NO);
        plan.setCreateTime(now);
        plan.setUpdateTime(now);
        studentStudyPlanService.add(plan);
        return convertPlan(plan, course, chapter);
    }

    /**
     * 更新学习计划完成状态：仅允许操作自己的计划，完成时记录完成时间
     */
    public void updatePlanCompleted(StudyPlanUpdateCompletedWebDTO dto) throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        StudentStudyPlan plan = studentStudyPlanService.getByPlanId(dto.getPlanId());
        if (plan == null || !Objects.equals(userId, plan.getStudentId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权操作该学习计划");
        }
        int completed = dto.getCompleted();
        Date finishTime = null;
        if (completed == COMPLETED_YES) {
            boolean alreadyFinished = plan.getCompleted() != null
                    && plan.getCompleted() == COMPLETED_YES
                    && plan.getFinishTime() != null;
            finishTime = alreadyFinished ? plan.getFinishTime() : new Date();
        }
        studentStudyPlanService.updateCompleted(plan.getPlanId(), completed, finishTime);
    }

    private boolean isCourseOpen(CourseInfo course) {
        return course.getStatus() != null && course.getStatus() == COURSE_STATUS_ENABLED
                && course.getRecordStatus() != null && course.getRecordStatus() == RECORD_STATUS_COMPLETED;
    }

    private List<String> loadClassCourseIds(Long classId) {
        CourseClassQuery query = new CourseClassQuery();
        query.setClassId(classId);
        return courseClassService.findListByParam(query).stream()
                .map(CourseClass::getCourseId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }

    private StudyPlanWebVO convertPlan(StudentStudyPlan plan, CourseInfo course, CourseChapter chapter) {
        StudyPlanWebVO vo = new StudyPlanWebVO();
        vo.setPlanId(plan.getPlanId());
        vo.setCourseId(plan.getCourseId());
        vo.setCourseName(course == null ? "" : course.getCourseName());
        vo.setChapterId(plan.getChapterId());
        vo.setChapterName(chapter == null ? null : chapter.getChapterName());
        vo.setPlanDate(plan.getPlanDate() == null ? null
                : DateUtils.format(plan.getPlanDate(), DateTimePatternEnum.YYYY_MM_DD.getPattern()));
        vo.setStartTime(plan.getStartTime() == null ? null
                : DateUtils.format(plan.getStartTime(), TIME_PATTERN));
        vo.setEndTime(plan.getEndTime() == null ? null
                : DateUtils.format(plan.getEndTime(), TIME_PATTERN));
        vo.setPriority(plan.getPriority());
        vo.setRemark(plan.getRemark());
        vo.setCompleted(plan.getCompleted());
        if (plan.getCompleted() != null && plan.getCompleted() == COMPLETED_YES && plan.getFinishTime() != null) {
            vo.setFinishTime(DateUtils.format(plan.getFinishTime(),
                    DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
        }
        return vo;
    }

    private StudyPlanChapterOptionWebVO convertChapterOption(CourseChapter chapter) {
        StudyPlanChapterOptionWebVO vo = new StudyPlanChapterOptionWebVO();
        vo.setChapterId(chapter.getChapterId());
        vo.setChapterName(chapter.getChapterName());
        return vo;
    }
}
