package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.SysNoticeSaveDTO;
import com.smart.campus.admin.entity.dto.SysNoticeStatusDTO;
import com.smart.campus.admin.entity.vo.ClassOptionVO;
import com.smart.campus.admin.entity.vo.MajorOptionVO;
import com.smart.campus.admin.entity.vo.SysNoticeFormOptionsVO;
import com.smart.campus.admin.entity.vo.SysNoticeVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysNotice;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.query.SysNoticeQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.MajorService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysNoticeService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
 * 公告管理业务编排
 * 负责公告主体维护、发布范围校验（全部用户 / 学生 / 指定班级 / 指定专业），
 * 以及发布人名称、发布目标名称的批量补全。列表关联数据均按当前页批量查询，避免 N+1。
 */
@Service
public class SysNoticeAdminBiz {

    /**
     * 发布范围：全部用户
     */
    private static final int SCOPE_ALL = 1;

    /**
     * 发布范围：学生
     */
    private static final int SCOPE_STUDENT = 2;

    /**
     * 发布范围：指定班级
     */
    private static final int SCOPE_CLASS = 3;

    /**
     * 发布范围：指定专业
     */
    private static final int SCOPE_MAJOR = 4;

    @Resource
    private SysNoticeService sysNoticeService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private MajorService majorService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private MessageSendService messageSendService;

    /**
     * 分页查询公告列表
     */
    public PaginationResultVo<SysNoticeVO> loadDataList(SysNoticeQuery query) {
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("create_time desc");
        }
        PaginationResultVo<SysNotice> page = sysNoticeService.findListByPage(query);
        List<SysNotice> list = page.getList();
        if (list.isEmpty()) {
            return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                    page.getPageTotal(), new ArrayList<>());
        }

        List<Long> publisherIds = list.stream()
                .map(SysNotice::getPublisherId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> publisherNameMap = loadUserNameMap(publisherIds);

        Map<String, List<Long>> targetIdsMap = new HashMap<>();
        List<Long> classIds = new ArrayList<>();
        List<Long> majorIds = new ArrayList<>();
        for (SysNotice po : list) {
            List<Long> ids = parseTargetIds(po.getTargetId());
            targetIdsMap.put(po.getNoticeId(), ids);
            if (Integer.valueOf(SCOPE_CLASS).equals(po.getPublishScope())) {
                classIds.addAll(ids);
            } else if (Integer.valueOf(SCOPE_MAJOR).equals(po.getPublishScope())) {
                majorIds.addAll(ids);
            }
        }
        Map<Long, String> classNameMap = loadClassNameMap(classIds);
        Map<Long, String> majorNameMap = loadMajorNameMap(majorIds);

        List<SysNoticeVO> voList = new ArrayList<>();
        for (SysNotice po : list) {
            SysNoticeVO vo = convert(po);
            vo.setPublisherName(publisherNameMap.get(po.getPublisherId()));
            List<Long> ids = targetIdsMap.getOrDefault(po.getNoticeId(), new ArrayList<>());
            vo.setTargetIds(ids);
            vo.setTargetNames(resolveTargetNames(po.getPublishScope(), ids, classNameMap, majorNameMap));
            voList.add(vo);
        }
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                page.getPageTotal(), voList);
    }

    /**
     * 公告详情
     */
    public SysNoticeVO detail(String noticeId) throws BusinessException {
        SysNotice po = requireNotice(noticeId);
        SysNoticeVO vo = convert(po);

        if (po.getPublisherId() != null) {
            SysUser publisher = sysUserService.getByUserId(po.getPublisherId());
            vo.setPublisherName(publisher == null ? null : publisher.getRealName());
        }

        List<Long> targetIds = parseTargetIds(po.getTargetId());
        vo.setTargetIds(targetIds);
        Map<Long, String> classNameMap = Integer.valueOf(SCOPE_CLASS).equals(po.getPublishScope())
                ? loadClassNameMap(targetIds) : new HashMap<>();
        Map<Long, String> majorNameMap = Integer.valueOf(SCOPE_MAJOR).equals(po.getPublishScope())
                ? loadMajorNameMap(targetIds) : new HashMap<>();
        vo.setTargetNames(resolveTargetNames(po.getPublishScope(), targetIds, classNameMap, majorNameMap));
        return vo;
    }

    /**
     * 公告表单下拉选项（班级 / 专业）
     */
    public SysNoticeFormOptionsVO getNoticeFormOptions() {
        ClassInfoQuery classQuery = new ClassInfoQuery();
        classQuery.setStatus(1);
        classQuery.setOrderBy("sort asc");
        List<ClassOptionVO> classes = classInfoService.findListByParam(classQuery).stream()
                .map(item -> new ClassOptionVO(item.getClassId(), item.getClassName()))
                .collect(Collectors.toList());

        MajorQuery majorQuery = new MajorQuery();
        majorQuery.setStatus(1);
        majorQuery.setOrderBy("sort asc");
        List<MajorOptionVO> majors = majorService.findListByParam(majorQuery).stream()
                .map(item -> new MajorOptionVO(item.getMajorId(), item.getMajorName()))
                .collect(Collectors.toList());

        SysNoticeFormOptionsVO options = new SysNoticeFormOptionsVO();
        options.setClasses(classes);
        options.setMajors(majors);
        return options;
    }

    /**
     * 新增公告
     */
    public void add(SysNoticeSaveDTO dto) throws BusinessException {
        String targetId = validateAndNormalize(dto);
        Date now = new Date();

        SysNotice bean = new SysNotice();
        bean.setNoticeId(newId());
        applySaveFields(bean, dto, targetId, now);
        bean.setPublisherId(AdminLoginContext.getUserId());
        bean.setPublishTime(Integer.valueOf(1).equals(dto.getStatus()) ? now : null);
        bean.setCreateTime(now);
        sysNoticeService.add(bean);
        if (Integer.valueOf(1).equals(bean.getStatus())) {
            sendNoticeMessage(bean);
        }
    }

    /**
     * 修改公告
     */
    public void update(SysNoticeSaveDTO dto) throws BusinessException {
        SysNotice exist = requireNotice(dto.getNoticeId());
        String targetId = validateAndNormalize(dto);
        Date now = new Date();

        SysNotice bean = new SysNotice();
        applySaveFields(bean, dto, targetId, now);
        // 仅在未发布 → 已发布时记录发布时间，编辑已发布公告不覆盖原发布时间
        if (Integer.valueOf(1).equals(dto.getStatus()) && !Integer.valueOf(1).equals(exist.getStatus())) {
            bean.setPublishTime(now);
        }
        sysNoticeService.updateByNoticeId(bean, exist.getNoticeId());

        // 未发布 → 已发布：向发布范围内学生下发公告消息
        if (Integer.valueOf(1).equals(dto.getStatus()) && !Integer.valueOf(1).equals(exist.getStatus())) {
            SysNotice notice = new SysNotice();
            BeanUtils.copyProperties(exist, notice);
            notice.setNoticeTitle(dto.getNoticeTitle());
            notice.setNoticeContent(dto.getNoticeContent());
            notice.setPublishScope(dto.getPublishScope());
            notice.setTargetId(targetId);
            sendNoticeMessage(notice);
        }
    }

    /**
     * 发布 / 撤回公告
     */
    public void updateStatus(SysNoticeStatusDTO dto) throws BusinessException {
        SysNotice exist = requireNotice(dto.getNoticeId());
        Integer status = dto.getStatus();
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
        Date now = new Date();
        SysNotice bean = new SysNotice();
        bean.setStatus(status);
        bean.setUpdateTime(now);
        if (status == 1 && !Integer.valueOf(1).equals(exist.getStatus())) {
            bean.setPublishTime(now);
        }
        sysNoticeService.updateByNoticeId(bean, exist.getNoticeId());
        if (status == 1 && !Integer.valueOf(1).equals(exist.getStatus())) {
            sendNoticeMessage(exist);
        }
    }

    /**
     * 删除公告
     */
    public void delete(String noticeId) throws BusinessException {
        SysNotice exist = requireNotice(noticeId);
        sysNoticeService.deleteByNoticeId(exist.getNoticeId());
    }

    /**
     * 校验并归一化公告入参，返回入库的 target_id 字符串
     */
    private String validateAndNormalize(SysNoticeSaveDTO dto) throws BusinessException {
        dto.setNoticeTitle(trim(dto.getNoticeTitle()));
        if (!StringUtils.hasText(dto.getNoticeTitle())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "公告标题不能为空");
        }
        if (dto.getNoticeTitle().length() > 200) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "公告标题最多 200 个字符");
        }

        dto.setNoticeContent(trim(dto.getNoticeContent()));
        if (!StringUtils.hasText(dto.getNoticeContent())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "公告正文不能为空");
        }

        Integer scope = dto.getPublishScope();
        if (scope == null || scope < SCOPE_ALL || scope > SCOPE_MAJOR) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "发布范围不正确");
        }

        List<Long> targetIds = dto.getTargetIds() == null ? new ArrayList<>() : dto.getTargetIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (scope == SCOPE_CLASS) {
            if (targetIds.isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择指定班级");
            }
            if (classInfoService.findListByClassIds(targetIds).size() != targetIds.size()) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "存在无效的班级，请刷新后重试");
            }
        } else if (scope == SCOPE_MAJOR) {
            if (targetIds.isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择指定专业");
            }
            if (majorService.findListByMajorIds(targetIds).size() != targetIds.size()) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "存在无效的专业，请刷新后重试");
            }
        } else {
            // 全部用户 / 学生无需发布目标，置空字符串覆盖表默认值，避免写入伪目标ID
            targetIds = new ArrayList<>();
        }
        dto.setTargetIds(targetIds);

        if (dto.getStatus() == null) {
            dto.setStatus(0);
        }
        if (dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }

        return targetIds.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private void applySaveFields(SysNotice bean, SysNoticeSaveDTO dto, String targetId, Date now) {
        bean.setNoticeTitle(dto.getNoticeTitle());
        bean.setNoticeContent(dto.getNoticeContent());
        bean.setPublishScope(dto.getPublishScope());
        bean.setTargetId(targetId);
        bean.setStatus(dto.getStatus());
        bean.setUpdateTime(now);
    }

    private List<String> resolveTargetNames(Integer publishScope, List<Long> targetIds,
                                            Map<Long, String> classNameMap, Map<Long, String> majorNameMap) {
        if (Integer.valueOf(SCOPE_CLASS).equals(publishScope)) {
            return targetIds.stream().map(classNameMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        }
        if (Integer.valueOf(SCOPE_MAJOR).equals(publishScope)) {
            return targetIds.stream().map(majorNameMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    private List<Long> parseTargetIds(String targetId) {
        List<Long> ids = new ArrayList<>();
        if (!StringUtils.hasText(targetId)) {
            return ids;
        }
        for (String part : targetId.split(",")) {
            String value = part.trim();
            if (value.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.valueOf(value));
            } catch (NumberFormatException ignored) {
                continue;
            }
        }
        return ids;
    }

    /**
     * 班级ID → 班级名称 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadClassNameMap(List<Long> classIds) {
        Map<Long, String> map = new HashMap<>();
        List<Long> distinctIds = classIds.stream()
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (ClassInfo classInfo : classInfoService.findListByClassIds(distinctIds)) {
            map.put(classInfo.getClassId(), classInfo.getClassName());
        }
        return map;
    }

    /**
     * 专业ID → 专业名称 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadMajorNameMap(List<Long> majorIds) {
        Map<Long, String> map = new HashMap<>();
        List<Long> distinctIds = majorIds.stream()
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (Major major : majorService.findListByMajorIds(distinctIds)) {
            map.put(major.getMajorId(), major.getMajorName());
        }
        return map;
    }

    /**
     * 发布人ID → 姓名 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadUserNameMap(List<Long> userIds) {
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
     * 发送公告消息：按发布范围解析接收学生，批量写入站内消息
     */
    private void sendNoticeMessage(SysNotice notice) {
        if (notice == null) {
            return;
        }
        List<Long> receiverIds = resolveNoticeReceiverIds(notice.getPublishScope(),
                parseTargetIds(notice.getTargetId()));
        if (receiverIds.isEmpty()) {
            return;
        }
        messageSendService.sendMessage(MessageTypeEnum.ANNOUNCEMENT.getType(), notice.getNoticeTitle(),
                notice.getNoticeContent(), notice.getNoticeId(), null, notice.getPublisherId(), receiverIds);
    }

    /**
     * 按发布范围解析学生用户ID集合：全部用户 / 学生 → 全部启用学生；指定班级 → 班级内学生；指定专业 → 专业下班级内学生
     */
    private List<Long> resolveNoticeReceiverIds(Integer publishScope, List<Long> targetIds) {
        if (Integer.valueOf(SCOPE_CLASS).equals(publishScope)) {
            return loadStudentIdsByClassIds(targetIds);
        }
        if (Integer.valueOf(SCOPE_MAJOR).equals(publishScope)) {
            if (targetIds == null || targetIds.isEmpty()) {
                return new ArrayList<>();
            }
            ClassInfoQuery classQuery = new ClassInfoQuery();
            classQuery.setMajorIds(targetIds);
            List<Long> classIds = classInfoService.findListByParam(classQuery).stream()
                    .map(ClassInfo::getClassId)
                    .collect(Collectors.toList());
            return loadStudentIdsByClassIds(classIds);
        }
        SysUserQuery userQuery = new SysUserQuery();
        userQuery.setRoleType(3);
        userQuery.setStatus(1);
        return sysUserService.findListByParam(userQuery).stream()
                .map(SysUser::getUserId)
                .collect(Collectors.toList());
    }

    private List<Long> loadStudentIdsByClassIds(List<Long> classIds) {
        if (classIds == null || classIds.isEmpty()) {
            return new ArrayList<>();
        }
        StudentQuery studentQuery = new StudentQuery();
        studentQuery.setClassIds(classIds);
        return studentService.findListByParam(studentQuery).stream()
                .map(Student::getUserId)
                .collect(Collectors.toList());
    }

    private SysNotice requireNotice(String noticeId) throws BusinessException {
        if (!StringUtils.hasText(noticeId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "公告ID不能为空");
        }
        SysNotice po = sysNoticeService.getByNoticeId(noticeId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "公告不存在");
        }
        return po;
    }

    private SysNoticeVO convert(SysNotice po) {
        SysNoticeVO vo = new SysNoticeVO();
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
