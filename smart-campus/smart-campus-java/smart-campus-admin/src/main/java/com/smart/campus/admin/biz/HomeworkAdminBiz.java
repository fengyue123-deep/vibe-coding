package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.SubmitBatchGradeDTO;
import com.smart.campus.admin.entity.dto.SubmitGradeDTO;
import com.smart.campus.admin.entity.vo.HomeworkChapterTreeVO;
import com.smart.campus.admin.entity.vo.HomeworkItemVO;
import com.smart.campus.admin.entity.vo.HomeworkLessonTreeVO;
import com.smart.campus.admin.entity.vo.HomeworkSubmitAdminVO;
import com.smart.campus.admin.entity.vo.PaperSubmitDetailAdminVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.PaperSubmitAnswer;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.CourseChapterQuery;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.CourseLessonQuery;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.entity.query.HomeworkSubmitQuery;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.PaperSubmitAnswerService;
import com.smart.campus.service.PaperSubmitResultService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 课后习题批改业务编排（管理端）
 * 课程 → 章节 → 课时 → 课后习题资源树；按课后习题资源查询课程班级下所有学生的提交情况；
 * 答卷详情与简答题人工批阅复用考试批阅的编排逻辑（paper_submit_* 表通用）。
 */
@Service
public class HomeworkAdminBiz {

    /**
     * 资源类型：课后习题
     */
    private static final int RESOURCE_TYPE_HOMEWORK = 3;

    /**
     * 提交类型：课后习题
     */
    private static final int SUBMIT_TYPE_HOMEWORK = 2;

    /**
     * 提交状态：未提交 / 待批阅 / 批阅完成
     */
    private static final int SUBMIT_STATUS_NONE = 0;
    private static final int SUBMIT_STATUS_PENDING = 1;
    private static final int SUBMIT_STATUS_FINISHED = 2;

    /**
     * 角色类型：学生
     */
    private static final Integer ROLE_STUDENT = 3;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private CourseChapterService courseChapterService;

    @Resource
    private CourseLessonService courseLessonService;

    @Resource
    private CourseResourceService courseResourceService;

    @Resource
    private CourseClassService courseClassService;

    @Resource
    private PaperInfoService paperInfoService;

    @Resource
    private PaperSubmitService paperSubmitService;

    @Resource
    private PaperSubmitAnswerService paperSubmitAnswerService;

    @Resource
    private PaperSubmitResultService paperSubmitResultService;

    @Resource
    private StudentService studentService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private PaperSubmitAdminBiz paperSubmitAdminBiz;

    /**
     * 加载课程章节 / 课时 / 课后习题树
     */
    public List<HomeworkChapterTreeVO> loadCourseHomeworkTree(String courseId) throws BusinessException {
        requireCourse(courseId);

        CourseChapterQuery chapterQuery = new CourseChapterQuery();
        chapterQuery.setCourseId(courseId);
        chapterQuery.setOrderBy("sort_order asc, create_time asc");
        List<CourseChapter> chapters = courseChapterService.findListByParam(chapterQuery);
        if (chapters.isEmpty()) {
            return new ArrayList<>();
        }

        CourseLessonQuery lessonQuery = new CourseLessonQuery();
        lessonQuery.setCourseId(courseId);
        lessonQuery.setOrderBy("sort_order asc, create_time asc");
        List<CourseLesson> lessons = courseLessonService.findListByParam(lessonQuery);

        CourseResourceQuery resourceQuery = new CourseResourceQuery();
        resourceQuery.setCourseId(courseId);
        resourceQuery.setResourceType(RESOURCE_TYPE_HOMEWORK);
        resourceQuery.setOrderBy("sort_order asc, create_time asc");
        List<CourseResource> resources = courseResourceService.findListByParam(resourceQuery).stream()
                .filter(item -> StringUtils.hasText(item.getLessonId()))
                .collect(Collectors.toList());

        List<String> paperIds = resources.stream()
                .map(CourseResource::getResourceId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        Map<String, PaperInfo> paperMap = new HashMap<>();
        if (!paperIds.isEmpty()) {
            for (PaperInfo paper : paperInfoService.findListByPaperIds(paperIds)) {
                paperMap.put(paper.getPaperId(), paper);
            }
        }

        Map<String, List<HomeworkItemVO>> homeworkMap = new HashMap<>();
        for (CourseResource resource : resources) {
            PaperInfo paper = paperMap.get(resource.getResourceId());
            HomeworkItemVO item = new HomeworkItemVO();
            item.setCourseResourceId(resource.getId());
            item.setPaperId(resource.getResourceId());
            item.setHomeworkName(paper == null ? "课后习题" : paper.getPaperName());
            item.setQuestionCount(paper == null ? null : paper.getQuestionCount());
            item.setTotalScore(paper == null ? null : paper.getTotalScore());
            homeworkMap.computeIfAbsent(resource.getLessonId(), key -> new ArrayList<>()).add(item);
        }

        Map<String, List<CourseLesson>> lessonMap = new HashMap<>();
        for (CourseLesson lesson : lessons) {
            lessonMap.computeIfAbsent(lesson.getChapterId(), key -> new ArrayList<>()).add(lesson);
        }

        List<HomeworkChapterTreeVO> voList = new ArrayList<>();
        for (CourseChapter chapter : chapters) {
            HomeworkChapterTreeVO chapterVO = new HomeworkChapterTreeVO();
            chapterVO.setChapterId(chapter.getChapterId());
            chapterVO.setChapterName(chapter.getChapterName());

            List<HomeworkLessonTreeVO> lessonVOList = new ArrayList<>();
            for (CourseLesson lesson : lessonMap.getOrDefault(chapter.getChapterId(), new ArrayList<>())) {
                List<HomeworkItemVO> homeworks = homeworkMap.getOrDefault(lesson.getLessonId(), new ArrayList<>());
                HomeworkLessonTreeVO lessonVO = new HomeworkLessonTreeVO();
                lessonVO.setLessonId(lesson.getLessonId());
                lessonVO.setLessonName(lesson.getLessonName());
                lessonVO.setHasHomework(!homeworks.isEmpty());
                lessonVO.setHomeworks(homeworks);
                lessonVOList.add(lessonVO);
            }
            chapterVO.setLessons(lessonVOList);
            chapterVO.setHasHomework(lessonVOList.stream()
                    .anyMatch(item -> Boolean.TRUE.equals(item.getHasHomework())));
            voList.add(chapterVO);
        }
        return voList;
    }

    /**
     * 分页查询课后习题学生提交情况（含未提交学生）
     */
    public PaginationResultVo<HomeworkSubmitAdminVO> loadSubmitList(HomeworkSubmitQuery query) throws BusinessException {
        if (query == null) {
            query = new HomeworkSubmitQuery();
        }
        CourseResource resource = requireHomeworkResource(query.getCourseResourceId());
        int pageNo = query.getPageNo() == null || query.getPageNo() < 1 ? 1 : query.getPageNo();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? PageSize.SIZE15.getSize() : query.getPageSize();

        // 课程所属班级 → 班级下所有学生
        CourseClassQuery courseClassQuery = new CourseClassQuery();
        courseClassQuery.setCourseId(resource.getCourseId());
        List<Long> classIds = courseClassService.findListByParam(courseClassQuery).stream()
                .map(CourseClass::getClassId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (classIds.isEmpty()) {
            return emptyPage(pageNo, pageSize);
        }

        StudentQuery studentQuery = new StudentQuery();
        studentQuery.setClassIds(classIds);
        studentQuery.setOrderBy("student_no asc, user_id asc");
        if (StringUtils.hasText(query.getStudentNameFuzzy())) {
            SysUserQuery userQuery = new SysUserQuery();
            userQuery.setRoleType(ROLE_STUDENT);
            userQuery.setRealNameFuzzy(query.getStudentNameFuzzy().trim());
            List<SysUser> matchedUsers = sysUserService.findListByParam(userQuery);
            if (matchedUsers.isEmpty()) {
                return emptyPage(pageNo, pageSize);
            }
            studentQuery.setUserIds(matchedUsers.stream()
                    .map(SysUser::getUserId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList()));
        }
        List<Student> students = studentService.findListByParam(studentQuery);
        if (students.isEmpty()) {
            return emptyPage(pageNo, pageSize);
        }

        // 该课后习题下所有提交记录与成绩汇总
        PaperSubmitQuery submitQuery = new PaperSubmitQuery();
        submitQuery.setCourseResourceId(resource.getId());
        submitQuery.setSubmitType(SUBMIT_TYPE_HOMEWORK);
        List<PaperSubmit> submits = paperSubmitService.findListByParam(submitQuery);
        Map<Long, PaperSubmit> submitMap = new HashMap<>();
        for (PaperSubmit submit : submits) {
            if (submit.getStudentId() != null) {
                submitMap.put(submit.getStudentId(), submit);
            }
        }
        List<String> submitIds = submits.stream()
                .map(PaperSubmit::getSubmitId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        Map<String, PaperSubmitResult> resultMap = new HashMap<>();
        if (!submitIds.isEmpty()) {
            for (PaperSubmitResult result : paperSubmitResultService.findListBySubmitIds(submitIds)) {
                resultMap.put(result.getSubmitId(), result);
            }
        }

        Map<Long, SysUser> userMap = loadUserMap(students.stream()
                .map(Student::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        Map<Long, String> classNameMap = loadClassNameMap(students.stream()
                .map(Student::getClassId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));

        List<HomeworkSubmitAdminVO> all = new ArrayList<>();
        for (Student student : students) {
            PaperSubmit submit = submitMap.get(student.getUserId());
            int status = resolveStatus(submit);
            if (query.getStatus() != null && query.getStatus() != status) {
                continue;
            }
            SysUser user = userMap.get(student.getUserId());
            HomeworkSubmitAdminVO vo = new HomeworkSubmitAdminVO();
            vo.setStudentId(student.getUserId());
            vo.setStudentNo(student.getStudentNo());
            vo.setStudentName(user == null ? null : user.getRealName());
            vo.setClassName(classNameMap.get(student.getClassId()));
            vo.setStatus(status);
            if (submit != null) {
                vo.setSubmitId(submit.getSubmitId());
                vo.setSubmitTime(submit.getSubmitTime());
                PaperSubmitResult result = resultMap.get(submit.getSubmitId());
                if (result != null) {
                    vo.setTotalScore(result.getTotalScore());
                    vo.setObjectiveScore(result.getObjectiveScore());
                    vo.setSubjectiveScore(result.getSubjectiveScore());
                    vo.setScore(result.getScore());
                    vo.setPassScore(result.getPassScore());
                    vo.setIsPass(result.getIsPass());
                    vo.setCorrectCount(result.getCorrectCount());
                    vo.setWrongCount(result.getWrongCount());
                    vo.setSubjectiveTotal(result.getSubjectiveTotal());
                    vo.setSubjectivePending(result.getSubjectivePending());
                }
            }
            all.add(vo);
        }

        int totalCount = all.size();
        int pageTotal = (totalCount + pageSize - 1) / pageSize;
        int start = Math.min((pageNo - 1) * pageSize, totalCount);
        int end = Math.min(start + pageSize, totalCount);
        List<HomeworkSubmitAdminVO> pageList = new ArrayList<>(all.subList(start, end));
        return new PaginationResultVo<>(totalCount, pageSize, pageNo, pageTotal, pageList);
    }

    /**
     * 课后习题答卷详情（含逐题明细）
     */
    public PaperSubmitDetailAdminVO detail(String submitId) throws BusinessException {
        PaperSubmit submit = requireHomeworkSubmit(submitId);
        return paperSubmitAdminBiz.detail(submit.getSubmitId());
    }

    /**
     * 课后习题简答题人工批阅（校验答卷属课后习题后复用考试批阅逻辑）
     */
    public void gradeAnswer(SubmitGradeDTO dto) throws BusinessException {
        if (dto == null || !StringUtils.hasText(dto.getAnswerId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细ID不能为空");
        }
        PaperSubmitAnswer answer = paperSubmitAnswerService.getByAnswerId(dto.getAnswerId());
        if (answer == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细不存在");
        }
        requireHomeworkSubmit(answer.getSubmitId());
        paperSubmitAdminBiz.gradeAnswer(dto);
    }

    /**
     * 一键批阅：一次性提交同一份课后习题答卷的多道简答题批阅结果
     */
    public int gradeBatch(SubmitBatchGradeDTO dto) throws BusinessException {
        if (dto == null || !StringUtils.hasText(dto.getSubmitId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "提交ID不能为空");
        }
        PaperSubmit submit = requireHomeworkSubmit(dto.getSubmitId());
        return paperSubmitAdminBiz.gradeBatch(submit.getSubmitId(), dto.getAnswers());
    }

    private int resolveStatus(PaperSubmit submit) {
        if (submit == null) {
            return SUBMIT_STATUS_NONE;
        }
        if (submit.getStatus() != null && submit.getStatus() == SUBMIT_STATUS_FINISHED) {
            return SUBMIT_STATUS_FINISHED;
        }
        return SUBMIT_STATUS_PENDING;
    }

    private <T> PaginationResultVo<T> emptyPage(int pageNo, int pageSize) {
        return new PaginationResultVo<>(0, pageSize, pageNo, 0, new ArrayList<>());
    }

    private CourseInfo requireCourse(String courseId) throws BusinessException {
        if (!StringUtils.hasText(courseId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程ID不能为空");
        }
        CourseInfo course = courseInfoService.getByCourseId(courseId);
        if (course == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程不存在");
        }
        return course;
    }

    private CourseResource requireHomeworkResource(String courseResourceId) throws BusinessException {
        if (!StringUtils.hasText(courseResourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题ID不能为空");
        }
        CourseResource resource = courseResourceService.getById(courseResourceId);
        if (resource == null || resource.getResourceType() == null
                || resource.getResourceType() != RESOURCE_TYPE_HOMEWORK) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题不存在");
        }
        return resource;
    }

    private PaperSubmit requireHomeworkSubmit(String submitId) throws BusinessException {
        if (!StringUtils.hasText(submitId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "提交ID不能为空");
        }
        PaperSubmit submit = paperSubmitService.getBySubmitId(submitId);
        if (submit == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答卷不存在");
        }
        if (submit.getSubmitType() == null || submit.getSubmitType() != SUBMIT_TYPE_HOMEWORK) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "仅支持课后习题答卷批阅");
        }
        return submit;
    }

    private Map<Long, SysUser> loadUserMap(List<Long> userIds) {
        Map<Long, SysUser> map = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(userIds)) {
            map.put(user.getUserId(), user);
        }
        return map;
    }

    private Map<Long, String> loadClassNameMap(List<Long> classIds) {
        Map<Long, String> map = new HashMap<>();
        if (classIds == null || classIds.isEmpty()) {
            return map;
        }
        for (ClassInfo classInfo : classInfoService.findListByClassIds(classIds)) {
            map.put(classInfo.getClassId(), classInfo.getClassName());
        }
        return map;
    }
}
