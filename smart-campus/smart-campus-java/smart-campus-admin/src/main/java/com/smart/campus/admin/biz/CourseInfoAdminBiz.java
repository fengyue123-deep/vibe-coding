package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.CourseSaveDTO;
import com.smart.campus.admin.entity.dto.CourseStatusDTO;
import com.smart.campus.admin.entity.vo.CourseInfoVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.CourseInfoQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.ResourceInfoService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 课程管理业务编排
 * 负责课程主体维护、班级关联事务重建、教师 / 班级 / 章节数 / 课时数批量补全，
 * 以及删除课程时的章节 → 课时 → 资源级联清理。
 */
@Service
public class CourseInfoAdminBiz {

    /**
     * 课程类型：必修
     */
    private static final int COURSE_TYPE_REQUIRED = 1;

    /**
     * 课程类型：选修
     */
    private static final int COURSE_TYPE_ELECTIVE = 2;

    /**
     * 学分上限
     */
    private static final BigDecimal MAX_CREDIT = new BigDecimal("20");

    /**
     * 总学时上限
     */
    private static final int MAX_TOTAL_HOURS = 500;

    /**
     * 角色类型：管理员
     */
    private static final Integer ROLE_ADMIN = 1;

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
    private ClassInfoService classInfoService;

    @Resource
    private ResourceInfoService resourceInfoService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private MessageSendService messageSendService;

    /**
     * 分页查询课程列表
     */
    public PaginationResultVo<CourseInfoVO> loadDataList(CourseInfoQuery query) {
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("sort_order asc, create_time desc");
        }
        PaginationResultVo<CourseInfo> page = courseInfoService.findListByPage(query);
        List<CourseInfo> list = page.getList();
        if (list.isEmpty()) {
            return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                    page.getPageTotal(), new ArrayList<>());
        }

        List<String> courseIds = list.stream().map(CourseInfo::getCourseId).collect(Collectors.toList());
        Map<String, Integer> chapterCountMap = toCountMap(courseChapterService.findCountGroupByCourseIds(courseIds));
        Map<String, Integer> lessonCountMap = toCountMap(courseLessonService.findCountGroupByCourseIds(courseIds));
        Map<String, List<Long>> classIdsMap = courseClassService.findListByCourseIds(courseIds).stream()
                .collect(Collectors.groupingBy(CourseClass::getCourseId,
                        Collectors.mapping(CourseClass::getClassId, Collectors.toList())));
        Map<Long, String> classNameMap = loadClassNameMap(classIdsMap.values().stream()
                .flatMap(List::stream).collect(Collectors.toList()));
        Map<Long, String> teacherNameMap = loadTeacherNameMap(list.stream()
                .map(CourseInfo::getTeacherId).collect(Collectors.toList()));

        List<CourseInfoVO> voList = new ArrayList<>();
        for (CourseInfo po : list) {
            CourseInfoVO vo = convert(po);
            List<Long> classIds = classIdsMap.getOrDefault(po.getCourseId(), new ArrayList<>());
            vo.setClassIds(classIds);
            vo.setClassNames(classIds.stream()
                    .map(classNameMap::get).filter(Objects::nonNull).collect(Collectors.toList()));
            vo.setChapterCount(chapterCountMap.getOrDefault(po.getCourseId(), 0));
            vo.setLessonCount(lessonCountMap.getOrDefault(po.getCourseId(), 0));
            vo.setTeacherName(teacherNameMap.get(po.getTeacherId()));
            voList.add(vo);
        }
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                page.getPageTotal(), voList);
    }

    /**
     * 课程详情（含班级、封面名称、章节 / 课时数量）
     */
    public CourseInfoVO detail(String courseId) throws BusinessException {
        CourseInfo po = requireCourse(courseId);
        CourseInfoVO vo = convert(po);

        // 授课教师取课程落库的 teacherId，与当前登录账号无关
        if (po.getTeacherId() != null) {
            vo.setTeacherName(loadTeacherNameMap(List.of(po.getTeacherId())).get(po.getTeacherId()));
        }

        List<Long> classIds = loadCourseClassIds(po.getCourseId());
        Map<Long, String> classNameMap = loadClassNameMap(classIds);
        vo.setClassIds(classIds);
        vo.setClassNames(classIds.stream()
                .map(classNameMap::get).filter(Objects::nonNull).collect(Collectors.toList()));

        if (StringUtils.hasText(po.getCoverResourceId())) {
            ResourceInfo cover = resourceInfoService.getByResourceId(po.getCoverResourceId());
            vo.setCoverResourceName(cover == null ? null : cover.getResourceName());
        }
        List<String> selfId = List.of(po.getCourseId());
        vo.setChapterCount(toCountMap(courseChapterService.findCountGroupByCourseIds(selfId))
                .getOrDefault(po.getCourseId(), 0));
        vo.setLessonCount(toCountMap(courseLessonService.findCountGroupByCourseIds(selfId))
                .getOrDefault(po.getCourseId(), 0));
        return vo;
    }

    /**
     * 新增课程（含班级关联）
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(CourseSaveDTO dto) throws BusinessException {
        validateAndNormalize(dto);
        Date now = new Date();

        CourseInfo bean = new CourseInfo();
        applySaveFields(bean, dto);
        bean.setCourseId(newId());
        // 默认授课教师为当前登录账号；管理员可为课程指定其它教师
        Long currentUserId = AdminLoginContext.getUserId();
        Long teacherId = dto.getTeacherId();
        if (currentUserIsAdmin(currentUserId) && teacherId != null) {
            requireTeacher(teacherId);
            bean.setTeacherId(teacherId);
        } else {
            bean.setTeacherId(currentUserId);
        }
        bean.setSortOrder(courseInfoService.findCountByParam(new CourseInfoQuery()) + 1);
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        courseInfoService.add(bean);

        saveCourseClasses(bean.getCourseId(), dto.getClassIds(), now);
        if (Integer.valueOf(1).equals(bean.getStatus())) {
            sendCourseNoticeMessage(bean, dto.getClassIds(), "新课程上线");
        }
    }

    /**
     * 修改课程（班级关联整体重建）
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(CourseSaveDTO dto) throws BusinessException {
        CourseInfo exist = requireCourse(dto.getCourseId());
        validateAndNormalize(dto);

        CourseInfo bean = new CourseInfo();
        applySaveFields(bean, dto);
        // 教师账号不可变更授课教师；管理员可重新指定
        if (currentUserIsAdmin(AdminLoginContext.getUserId()) && dto.getTeacherId() != null) {
            requireTeacher(dto.getTeacherId());
            bean.setTeacherId(dto.getTeacherId());
        }
        bean.setUpdateTime(new Date());
        courseInfoService.updateByCourseId(bean, exist.getCourseId());

        courseClassService.deleteByCourseId(exist.getCourseId());
        saveCourseClasses(exist.getCourseId(), dto.getClassIds(), new Date());
    }

    /**
     * 修改课程状态（列表内启用 / 停用）
     */
    public void updateStatus(CourseStatusDTO dto) throws BusinessException {
        CourseInfo exist = requireCourse(dto.getCourseId());
        Integer status = dto.getStatus();
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
        CourseInfo bean = new CourseInfo();
        bean.setStatus(status);
        bean.setUpdateTime(new Date());
        courseInfoService.updateByCourseId(bean, exist.getCourseId());
        if (status == 1 && !Integer.valueOf(1).equals(exist.getStatus())) {
            sendCourseNoticeMessage(exist, loadCourseClassIds(exist.getCourseId()), "课程已开放");
        }
    }

    /**
     * 删除课程（章节、课时、资源、班级关联级联清理）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(String courseId) throws BusinessException {
        CourseInfo exist = requireCourse(courseId);
        courseResourceService.deleteByCourseId(exist.getCourseId());
        courseLessonService.deleteByCourseId(exist.getCourseId());
        courseChapterService.deleteByCourseId(exist.getCourseId());
        courseClassService.deleteByCourseId(exist.getCourseId());
        courseInfoService.deleteByCourseId(exist.getCourseId());
    }

    /**
     * 校验并归一化课程入参
     */
    private void validateAndNormalize(CourseSaveDTO dto) throws BusinessException {
        dto.setCourseName(dto.getCourseName() == null ? null : dto.getCourseName().trim());
        if (!StringUtils.hasText(dto.getCourseName())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程名称不能为空");
        }
        if (dto.getCourseName().length() > 200) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程名称最多 200 个字符");
        }
        Integer courseType = dto.getCourseType();
        if (courseType == null || (courseType != COURSE_TYPE_REQUIRED && courseType != COURSE_TYPE_ELECTIVE)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程类型不正确");
        }
        dto.setDescription(trim(dto.getDescription()));
        if (dto.getDescription() != null && dto.getDescription().length() > 1000) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程简介最多 1000 个字符");
        }
        if (dto.getCredit() == null) {
            dto.setCredit(BigDecimal.ZERO);
        }
        if (dto.getCredit().compareTo(BigDecimal.ZERO) < 0 || dto.getCredit().compareTo(MAX_CREDIT) > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "学分需在 0 ~ " + MAX_CREDIT + " 之间");
        }
        if (dto.getTotalHours() == null) {
            dto.setTotalHours(0);
        }
        if (dto.getTotalHours() < 0 || dto.getTotalHours() > MAX_TOTAL_HOURS) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "总学时需在 0 ~ " + MAX_TOTAL_HOURS + " 之间");
        }
        if (dto.getStatus() == null) {
            dto.setStatus(1);
        }
        if (dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
        if (dto.getRecordStatus() == null) {
            dto.setRecordStatus(0);
        }
        if (dto.getRecordStatus() != 0 && dto.getRecordStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "录制状态不正确");
        }
        if (dto.getClassIds() != null) {
            dto.setClassIds(dto.getClassIds().stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList()));
        }
    }

    private void applySaveFields(CourseInfo bean, CourseSaveDTO dto) {
        bean.setCourseName(dto.getCourseName());
        bean.setCourseType(dto.getCourseType());
        bean.setCoverResourceId(dto.getCoverResourceId());
        bean.setDescription(dto.getDescription());
        bean.setCredit(dto.getCredit());
        bean.setTotalHours(dto.getTotalHours());
        bean.setRecordStatus(dto.getRecordStatus());
        bean.setStatus(dto.getStatus());
    }

    /**
     * 按班级ID集合重建课程班级关联
     */
    private void saveCourseClasses(String courseId, List<Long> classIds, Date now) {
        if (classIds == null || classIds.isEmpty()) {
            return;
        }
        List<CourseClass> beans = classIds.stream().map(classId -> {
            CourseClass bean = new CourseClass();
            bean.setCourseId(courseId);
            bean.setClassId(classId);
            bean.setCreateTime(now);
            return bean;
        }).collect(Collectors.toList());
        courseClassService.addBatch(beans);
    }

    private List<Long> loadCourseClassIds(String courseId) {
        CourseClassQuery query = new CourseClassQuery();
        query.setCourseId(courseId);
        return courseClassService.findListByParam(query).stream()
                .map(CourseClass::getClassId)
                .collect(Collectors.toList());
    }

    /**
     * 向课程关联班级学生下发课程通知消息
     */
    private void sendCourseNoticeMessage(CourseInfo course, List<Long> classIds, String titlePrefix) {
        if (course == null || classIds == null || classIds.isEmpty()) {
            return;
        }
        List<Long> distinctClassIds = classIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (distinctClassIds.isEmpty()) {
            return;
        }
        StudentQuery studentQuery = new StudentQuery();
        studentQuery.setClassIds(distinctClassIds);
        List<Long> receiverIds = studentService.findListByParam(studentQuery).stream()
                .map(Student::getUserId)
                .collect(Collectors.toList());
        if (receiverIds.isEmpty()) {
            return;
        }
        String title = titlePrefix + "：" + course.getCourseName();
        StringBuilder content = new StringBuilder();
        content.append("课程《").append(course.getCourseName()).append("》已开放学习");
        if (StringUtils.hasText(course.getDescription())) {
            content.append("，").append(course.getDescription());
        }
        content.append("，点击查看课程详情。");
        messageSendService.sendMessage(MessageTypeEnum.COURSE_NOTICE.getType(), title, content.toString(),
                course.getCourseId(), course.getCourseId(), course.getTeacherId(), receiverIds);
    }

    /**
     * 班级ID → 班级名称 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadClassNameMap(List<Long> classIds) {
        Map<Long, String> map = new HashMap<>();
        List<Long> distinctIds = classIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (ClassInfo classInfo : classInfoService.findListByClassIds(distinctIds)) {
            map.put(classInfo.getClassId(), classInfo.getClassName());
        }
        return map;
    }

    /**
     * 教师ID → 姓名 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadTeacherNameMap(List<Long> teacherIds) {
        Map<Long, String> map = new HashMap<>();
        Set<Long> distinctIds = teacherIds.stream()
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
    private Map<String, Integer> toCountMap(List<Map<String, Object>> rows) {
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

    /**
     * 当前登录账号是否为管理员
     */
    private boolean currentUserIsAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        SysUser user = sysUserService.getByUserId(userId);
        return user != null && ROLE_ADMIN.equals(user.getRoleType());
    }

    /**
     * 校验授课教师账号存在
     */
    private void requireTeacher(Long teacherId) throws BusinessException {
        SysUser user = sysUserService.getByUserId(teacherId);
        if (user == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "授课教师不存在");
        }
    }

    private CourseInfo requireCourse(String courseId) throws BusinessException {
        if (!StringUtils.hasText(courseId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程ID不能为空");
        }
        CourseInfo po = courseInfoService.getByCourseId(courseId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程不存在");
        }
        return po;
    }

    private CourseInfoVO convert(CourseInfo po) {
        CourseInfoVO vo = new CourseInfoVO();
        BeanUtils.copyProperties(po, vo);
        return vo;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
