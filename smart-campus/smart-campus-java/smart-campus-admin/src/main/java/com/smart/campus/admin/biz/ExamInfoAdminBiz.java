package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.ExamSaveDTO;
import com.smart.campus.admin.entity.dto.ExamStatusDTO;
import com.smart.campus.admin.entity.vo.CourseOptionVO;
import com.smart.campus.admin.entity.vo.ExamClassOptionVO;
import com.smart.campus.admin.entity.vo.ExamFormOptionsVO;
import com.smart.campus.admin.entity.vo.ExamInfoVO;
import com.smart.campus.admin.entity.vo.PaperOptionVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.ExamClass;
import com.smart.campus.entity.po.ExamInfo;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.CourseInfoQuery;
import com.smart.campus.entity.query.ExamClassQuery;
import com.smart.campus.entity.query.ExamInfoQuery;
import com.smart.campus.entity.query.PaperInfoQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.ExamClassService;
import com.smart.campus.service.ExamInfoService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.DateUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 考试管理业务编排
 * 负责考试主体维护、考试班级关联事务重建，以及试卷名称 / 课程名称 / 创建人 / 班级信息批量补全。
 * 列表关联数据均按当前页 IN 批量查询，避免 N+1。
 */
@Service
public class ExamInfoAdminBiz {

    /**
     * 试卷类型：考试试卷
     */
    private static final int PAPER_TYPE_EXAM = 2;

    @Resource
    private ExamInfoService examInfoService;

    @Resource
    private ExamClassService examClassService;

    @Resource
    private PaperInfoService paperInfoService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private MessageSendService messageSendService;

    /**
     * 分页查询考试列表
     */
    public PaginationResultVo<ExamInfoVO> loadDataList(ExamInfoQuery query) {
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("start_time desc, create_time desc");
        }
        PaginationResultVo<ExamInfo> page = examInfoService.findListByPage(query);
        List<ExamInfo> list = page.getList();
        if (list.isEmpty()) {
            return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                    page.getPageTotal(), new ArrayList<>());
        }

        List<String> examIds = list.stream().map(ExamInfo::getExamId).collect(Collectors.toList());
        List<String> paperIds = list.stream()
                .map(ExamInfo::getPaperId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> courseIds = list.stream()
                .map(ExamInfo::getCourseId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> creatorIds = list.stream()
                .map(ExamInfo::getCreatorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());

        Map<String, String> paperNameMap = paperInfoService.findListByPaperIds(paperIds).stream()
                .collect(Collectors.toMap(PaperInfo::getPaperId, PaperInfo::getPaperName, (a, b) -> a));
        Map<String, String> courseNameMap = courseInfoService.findListByCourseIds(courseIds).stream()
                .collect(Collectors.toMap(CourseInfo::getCourseId, CourseInfo::getCourseName, (a, b) -> a));
        Map<Long, String> creatorNameMap = loadCreatorNameMap(creatorIds);
        Map<String, List<Long>> classIdsMap = loadExamClassIdsMap(examIds);
        Map<Long, String> classNameMap = loadClassNameMap(classIdsMap.values().stream()
                .flatMap(List::stream).collect(Collectors.toList()));

        List<ExamInfoVO> voList = new ArrayList<>();
        for (ExamInfo po : list) {
            ExamInfoVO vo = convert(po);
            vo.setPaperName(paperNameMap.get(po.getPaperId()));
            vo.setCourseName(courseNameMap.get(po.getCourseId()));
            vo.setCreatorName(creatorNameMap.get(po.getCreatorId()));
            List<Long> classIds = classIdsMap.getOrDefault(po.getExamId(), new ArrayList<>());
            vo.setClassIds(classIds);
            vo.setClassNames(classIds.stream()
                    .map(classNameMap::get).filter(Objects::nonNull).collect(Collectors.toList()));
            voList.add(vo);
        }
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                page.getPageTotal(), voList);
    }

    /**
     * 考试详情（含试卷 / 课程名称、创建人、参考班级）
     */
    public ExamInfoVO detail(String examId) throws BusinessException {
        ExamInfo po = requireExam(examId);
        ExamInfoVO vo = convert(po);

        if (StringUtils.hasText(po.getPaperId())) {
            PaperInfo paper = paperInfoService.getByPaperId(po.getPaperId());
            vo.setPaperName(paper == null ? null : paper.getPaperName());
        }
        if (StringUtils.hasText(po.getCourseId())) {
            CourseInfo course = courseInfoService.getByCourseId(po.getCourseId());
            vo.setCourseName(course == null ? null : course.getCourseName());
        }
        if (po.getCreatorId() != null) {
            SysUser creator = sysUserService.getByUserId(po.getCreatorId());
            vo.setCreatorName(creator == null ? null : creator.getRealName());
        }

        List<Long> classIds = loadExamClassIds(po.getExamId());
        Map<Long, String> classNameMap = loadClassNameMap(classIds);
        vo.setClassIds(classIds);
        vo.setClassNames(classIds.stream()
                .map(classNameMap::get).filter(Objects::nonNull).collect(Collectors.toList()));
        return vo;
    }

    /**
     * 考试表单下拉选项（考试试卷 / 所属课程 / 参考班级）
     */
    public ExamFormOptionsVO getExamFormOptions() {
        // 考试试卷取「试卷管理」中考试类型（paper_type=2）且启用的试卷
        PaperInfoQuery paperQuery = new PaperInfoQuery();
        paperQuery.setPaperType(PAPER_TYPE_EXAM);
        paperQuery.setStatus(1);
        paperQuery.setOrderBy("create_time desc");
        List<PaperOptionVO> papers = paperInfoService.findListByParam(paperQuery).stream()
                .map(item -> new PaperOptionVO(item.getPaperId(), item.getPaperName(), item.getTotalScore(),
                        item.getDuration(), item.getPassScore()))
                .collect(Collectors.toList());

        CourseInfoQuery courseQuery = new CourseInfoQuery();
        courseQuery.setStatus(1);
        courseQuery.setOrderBy("sort_order asc, create_time desc");
        List<CourseOptionVO> courses = courseInfoService.findListByParam(courseQuery).stream()
                .map(item -> new CourseOptionVO(item.getCourseId(), item.getCourseName()))
                .collect(Collectors.toList());

        ClassInfoQuery classQuery = new ClassInfoQuery();
        classQuery.setStatus(1);
        classQuery.setOrderBy("sort asc");
        List<ExamClassOptionVO> classes = classInfoService.findListByParam(classQuery).stream()
                .map(item -> new ExamClassOptionVO(item.getClassId(), item.getClassName()))
                .collect(Collectors.toList());

        ExamFormOptionsVO options = new ExamFormOptionsVO();
        options.setPapers(papers);
        options.setCourses(courses);
        options.setClasses(classes);
        return options;
    }

    /**
     * 新增考试（含考试班级关联）
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(ExamSaveDTO dto) throws BusinessException {
        PaperInfo paper = validateAndNormalize(dto);
        Date now = new Date();

        ExamInfo bean = new ExamInfo();
        applySaveFields(bean, dto, paper);
        bean.setExamId(newId());
        bean.setCreatorId(AdminLoginContext.getUserId());
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        examInfoService.add(bean);

        saveExamClasses(bean.getExamId(), dto.getClassIds(), now);
        if (Integer.valueOf(1).equals(bean.getStatus())) {
            sendExamArrangeMessage(bean, dto.getClassIds(), "考试安排");
        }
    }

    /**
     * 修改考试（考试班级关联整体重建）
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(ExamSaveDTO dto) throws BusinessException {
        ExamInfo exist = requireExam(dto.getExamId());
        PaperInfo paper = validateAndNormalize(dto);

        ExamInfo bean = new ExamInfo();
        applySaveFields(bean, dto, paper);
        bean.setUpdateTime(new Date());
        examInfoService.updateByExamId(bean, exist.getExamId());

        examClassService.deleteByExamId(exist.getExamId());
        saveExamClasses(exist.getExamId(), dto.getClassIds(), new Date());
        if (Integer.valueOf(1).equals(dto.getStatus())) {
            bean.setExamId(exist.getExamId());
            bean.setCreatorId(exist.getCreatorId());
            sendExamArrangeMessage(bean, dto.getClassIds(), "考试安排更新");
        }
    }

    /**
     * 修改考试状态（列表内启用 / 停用）
     */
    public void updateStatus(ExamStatusDTO dto) throws BusinessException {
        ExamInfo exist = requireExam(dto.getExamId());
        Integer status = dto.getStatus();
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
        ExamInfo bean = new ExamInfo();
        bean.setStatus(status);
        bean.setUpdateTime(new Date());
        examInfoService.updateByExamId(bean, exist.getExamId());
        if (status == 1 && !Integer.valueOf(1).equals(exist.getStatus())) {
            sendExamArrangeMessage(exist, loadExamClassIds(exist.getExamId()), "考试安排");
        }
    }

    /**
     * 删除考试（考试班级关联一并清理）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(String examId) throws BusinessException {
        ExamInfo exist = requireExam(examId);
        examClassService.deleteByExamId(exist.getExamId());
        examInfoService.deleteByExamId(exist.getExamId());
    }

    /**
     * 校验并归一化考试入参
     */
    private PaperInfo validateAndNormalize(ExamSaveDTO dto) throws BusinessException {
        dto.setExamName(trim(dto.getExamName()));
        if (!StringUtils.hasText(dto.getExamName())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试名称不能为空");
        }
        if (dto.getExamName().length() > 200) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试名称最多 200 个字符");
        }

        dto.setCourseId(trim(dto.getCourseId()));
        if (!StringUtils.hasText(dto.getCourseId())) {
            dto.setCourseId(null);
        } else if (courseInfoService.getByCourseId(dto.getCourseId()) == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "所属课程不存在");
        }

        dto.setPaperId(trim(dto.getPaperId()));
        if (!StringUtils.hasText(dto.getPaperId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试试卷不能为空");
        }
        PaperInfo paper = paperInfoService.getByPaperId(dto.getPaperId());
        if (paper == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试试卷不存在");
        }
        if (!Integer.valueOf(PAPER_TYPE_EXAM).equals(paper.getPaperType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "只能选择考试类型的试卷");
        }

        if (dto.getStartTime() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "开考时间不能为空");
        }
        if (dto.getEndTime() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "截止时间不能为空");
        }
        if (!dto.getEndTime().after(dto.getStartTime())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "截止时间必须晚于开考时间");
        }

        dto.setDescription(trim(dto.getDescription()));
        if (dto.getDescription() != null && dto.getDescription().length() > 1000) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试说明最多 1000 个字符");
        }

        if (dto.getStatus() == null) {
            dto.setStatus(1);
        }
        if (dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }

        List<Long> classIds = dto.getClassIds() == null ? new ArrayList<>() : dto.getClassIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        dto.setClassIds(classIds);
        if (!classIds.isEmpty() && classInfoService.findListByClassIds(classIds).size() != classIds.size()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "存在无效的参考班级，请刷新后重试");
        }
        return paper;
    }

    private void applySaveFields(ExamInfo bean, ExamSaveDTO dto, PaperInfo paper) {
        bean.setExamName(dto.getExamName());
        bean.setCourseId(dto.getCourseId());
        bean.setPaperId(dto.getPaperId());
        bean.setStartTime(dto.getStartTime());
        bean.setEndTime(dto.getEndTime());
        // 考试时长 / 及格分直接取所选用试卷的配置，无需单独填写
        bean.setDuration(paper.getDuration() == null ? 0 : paper.getDuration());
        bean.setPassScore(paper.getPassScore() == null ? BigDecimal.ZERO : paper.getPassScore());
        bean.setDescription(dto.getDescription());
        bean.setStatus(dto.getStatus());
    }

    /**
     * 按班级ID集合重建考试班级关联
     */
    private void saveExamClasses(String examId, List<Long> classIds, Date now) {
        if (classIds == null || classIds.isEmpty()) {
            return;
        }
        List<ExamClass> beans = classIds.stream().map(classId -> {
            ExamClass bean = new ExamClass();
            bean.setExamId(examId);
            bean.setClassId(classId);
            bean.setCreateTime(now);
            return bean;
        }).collect(Collectors.toList());
        examClassService.addBatch(beans);
    }

    private List<Long> loadExamClassIds(String examId) {
        ExamClassQuery query = new ExamClassQuery();
        query.setExamId(examId);
        return examClassService.findListByParam(query).stream()
                .map(ExamClass::getClassId)
                .collect(Collectors.toList());
    }

    /**
     * 考试ID → 班级ID集合 映射（当前页批量查询，避免 N+1）
     */
    private Map<String, List<Long>> loadExamClassIdsMap(List<String> examIds) {
        Map<String, List<Long>> map = new HashMap<>();
        for (ExamClass row : examClassService.findListByExamIds(examIds)) {
            map.computeIfAbsent(row.getExamId(), key -> new ArrayList<>()).add(row.getClassId());
        }
        return map;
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
     * 创建人ID → 姓名 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadCreatorNameMap(List<Long> userIds) {
        Map<Long, String> map = new HashMap<>();
        Set<Long> distinctIds = userIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(distinctIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    /**
     * 向参考班级学生下发考试安排消息
     */
    private void sendExamArrangeMessage(ExamInfo exam, List<Long> classIds, String titlePrefix) {
        if (exam == null || classIds == null || classIds.isEmpty()) {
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

        String title = titlePrefix + "：" + exam.getExamName();
        StringBuilder content = new StringBuilder();
        content.append("考试《").append(exam.getExamName()).append("》");
        if (StringUtils.hasText(exam.getCourseId())) {
            CourseInfo course = courseInfoService.getByCourseId(exam.getCourseId());
            if (course != null && StringUtils.hasText(course.getCourseName())) {
                content.append("（所属课程：").append(course.getCourseName()).append("）");
            }
        }
        content.append("将于 ").append(formatDate(exam.getStartTime())).append(" 开考，")
                .append(formatDate(exam.getEndTime())).append(" 截止，考试时长 ")
                .append(exam.getDuration() == null ? 0 : exam.getDuration())
                .append(" 分钟，请提前做好准备。");
        messageSendService.sendMessage(MessageTypeEnum.EXAM_ARRANGE.getType(), title, content.toString(),
                exam.getExamId(), exam.getCourseId(), exam.getCreatorId(), receiverIds);
    }

    private String formatDate(Date date) {
        return date == null ? "" : DateUtils.format(date, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern());
    }

    private ExamInfo requireExam(String examId) throws BusinessException {
        if (!StringUtils.hasText(examId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试ID不能为空");
        }
        ExamInfo po = examInfoService.getByExamId(examId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试不存在");
        }
        return po;
    }

    private ExamInfoVO convert(ExamInfo po) {
        ExamInfoVO vo = new ExamInfoVO();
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
