package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.TeacherSaveDTO;
import com.smart.campus.admin.entity.vo.TeacherVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.po.Teacher;
import com.smart.campus.entity.po.TeacherClass;
import com.smart.campus.entity.po.TeacherDepartment;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.query.TeacherClassQuery;
import com.smart.campus.entity.query.TeacherDepartmentQuery;
import com.smart.campus.entity.query.TeacherQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.DepartmentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.service.TeacherClassService;
import com.smart.campus.service.TeacherDepartmentService;
import com.smart.campus.service.TeacherService;
import com.smart.campus.utils.PasswordUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 教师管理业务编排
 * sys_user（角色=教师）、teacher 与 teacher_class 需同步维护；
 * 姓名 / 状态筛选先查 sys_user 解析用户ID集合，再用 IN 条件分页，保证分页结果准确。
 */
@Service
public class TeacherAdminBiz {

    /**
     * 角色类型：教师
     */
    private static final Integer ROLE_TEACHER = 2;

    @Resource
    private TeacherService teacherService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private DepartmentService departmentService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private TeacherClassService teacherClassService;

    @Resource
    private TeacherDepartmentService teacherDepartmentService;

    /**
     * 分页查询教师列表
     */
    public PaginationResultVo<TeacherVO> loadDataList(TeacherQuery query) {
        Integer pageNo = query.getPageNo() == null ? 1 : query.getPageNo();
        Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
        // 姓名 / 状态存在时先解析用户ID集合，查不到直接返回空页
        if (StringUtils.hasText(query.getRealNameFuzzy()) || query.getStatus() != null) {
            SysUserQuery userQuery = new SysUserQuery();
            userQuery.setRoleType(ROLE_TEACHER);
            userQuery.setRealNameFuzzy(query.getRealNameFuzzy());
            userQuery.setStatus(query.getStatus());
            List<SysUser> users = sysUserService.findListByParam(userQuery);
            if (users.isEmpty()) {
                return new PaginationResultVo<>(0, pageSize, pageNo, 0, new ArrayList<>());
            }
            query.setUserIds(users.stream().map(SysUser::getUserId).collect(Collectors.toList()));
        }
        // 院系筛选按 teacher_department 关联表解析教师ID集合（教师可多院系）
        if (query.getDepartmentId() != null) {
            TeacherDepartmentQuery departmentQuery = new TeacherDepartmentQuery();
            departmentQuery.setDepartmentId(query.getDepartmentId());
            List<Long> departmentTeacherIds = teacherDepartmentService.findListByParam(departmentQuery).stream()
                    .map(TeacherDepartment::getTeacherId)
                    .distinct()
                    .collect(Collectors.toList());
            if (departmentTeacherIds.isEmpty()) {
                return new PaginationResultVo<>(0, pageSize, pageNo, 0, new ArrayList<>());
            }
            if (query.getUserIds() == null) {
                query.setUserIds(departmentTeacherIds);
            } else {
                Set<Long> departmentTeacherIdSet = new HashSet<>(departmentTeacherIds);
                List<Long> userIds = query.getUserIds().stream()
                        .filter(departmentTeacherIdSet::contains)
                        .collect(Collectors.toList());
                if (userIds.isEmpty()) {
                    return new PaginationResultVo<>(0, pageSize, pageNo, 0, new ArrayList<>());
                }
                query.setUserIds(userIds);
            }
            // 已通过关联表解析，避免再按 teacher.department_id 单值过滤
            query.setDepartmentId(null);
        }
        if (query.getOrderBy() == null || query.getOrderBy().isEmpty()) {
            query.setOrderBy("user_id asc");
        }
        PaginationResultVo<Teacher> page = teacherService.findListByPage(query);
        List<Long> teacherIds = page.getList().stream().map(Teacher::getUserId).collect(Collectors.toList());
        Map<Long, SysUser> userMap = loadUserMap(teacherIds);
        Map<Long, String> departmentNameMap = loadDepartmentNameMap();
        Map<Long, String> classNameMap = loadClassNameMap();
        Map<Long, List<Long>> teacherClassMap = loadTeacherClassMap(teacherIds);
        Map<Long, List<Long>> teacherDepartmentMap = loadTeacherDepartmentMap(teacherIds);
        List<TeacherVO> voList = page.getList().stream()
                .map(po -> convert(po, userMap.get(po.getUserId()), departmentNameMap, classNameMap,
                        teacherClassMap, teacherDepartmentMap))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 新增教师（登录账号 / 工号唯一校验）
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(TeacherSaveDTO dto) throws BusinessException {
        if (sysUserService.getByUsername(dto.getUsername()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "登录账号已存在");
        }
        if (teacherService.getByTeacherNo(dto.getTeacherNo()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "工号已存在");
        }
        checkPhoneUnique(dto.getPhone(), null);
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "登录密码不能为空");
        }
        Date now = new Date();
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtils.encrypt(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setRoleType(ROLE_TEACHER);
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        Long primaryDepartmentId = firstId(dto.getDepartmentIds());
        user.setDepartmentId(primaryDepartmentId == null ? null : primaryDepartmentId.intValue());
        user.setClassId(joinClassIds(dto.getClassIds()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        user.setCreateTime(now);
        user.setUpdateTime(now);
        sysUserService.add(user);

        Teacher bean = new Teacher();
        bean.setUserId(user.getUserId());
        bean.setTeacherNo(dto.getTeacherNo());
        bean.setDepartmentId(primaryDepartmentId);
        bean.setTitle(dto.getTitle());
        bean.setEntryDate(dto.getEntryDate());
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        teacherService.add(bean);

        saveTeacherClasses(user.getUserId(), dto.getClassIds(), now);
        saveTeacherDepartments(user.getUserId(), dto.getDepartmentIds(), now);
    }

    /**
     * 修改教师（登录账号 / 工号唯一校验，排除自身；密码留空不修改；带班关系全量重写）
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(TeacherSaveDTO dto) throws BusinessException {
        SysUser existUser = sysUserService.getByUsername(dto.getUsername());
        if (existUser != null && !existUser.getUserId().equals(dto.getUserId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "登录账号已存在");
        }
        Teacher existTeacher = teacherService.getByTeacherNo(dto.getTeacherNo());
        if (existTeacher != null && !existTeacher.getUserId().equals(dto.getUserId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "工号已存在");
        }
        checkPhoneUnique(dto.getPhone(), dto.getUserId());
        Date now = new Date();
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender());
        Long primaryDepartmentId = firstId(dto.getDepartmentIds());
        user.setDepartmentId(primaryDepartmentId == null ? null : primaryDepartmentId.intValue());
        user.setClassId(joinClassIds(dto.getClassIds()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(PasswordUtils.encrypt(dto.getPassword()));
        }
        user.setUpdateTime(now);
        sysUserService.updateByUserId(user, dto.getUserId());

        Teacher bean = new Teacher();
        bean.setTeacherNo(dto.getTeacherNo());
        bean.setDepartmentId(primaryDepartmentId);
        bean.setTitle(dto.getTitle());
        bean.setEntryDate(dto.getEntryDate());
        bean.setUpdateTime(now);
        teacherService.updateByUserId(bean, dto.getUserId());

        teacherClassService.deleteByTeacherId(dto.getUserId());
        saveTeacherClasses(dto.getUserId(), dto.getClassIds(), now);
        teacherDepartmentService.deleteByTeacherId(dto.getUserId());
        saveTeacherDepartments(dto.getUserId(), dto.getDepartmentIds(), now);
    }

    /**
     * 删除教师（先删带班 / 院系关联，再删教师信息，最后删用户；满足外键顺序）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        teacherClassService.deleteByTeacherId(userId);
        teacherDepartmentService.deleteByTeacherId(userId);
        teacherService.deleteByUserId(userId);
        sysUserService.deleteByUserId(userId);
    }

    /**
     * 教师详情
     */
    public TeacherVO detail(Long userId) {
        Teacher po = teacherService.getByUserId(userId);
        if (po == null) {
            return null;
        }
        List<Long> teacherIds = new ArrayList<>();
        teacherIds.add(userId);
        return convert(po, sysUserService.getByUserId(userId), loadDepartmentNameMap(),
                loadClassNameMap(), loadTeacherClassMap(teacherIds), loadTeacherDepartmentMap(teacherIds));
    }

    /**
     * 重写教师带班关系
     */
    private void saveTeacherClasses(Long teacherId, List<Long> classIds, Date now) {
        if (classIds == null || classIds.isEmpty()) {
            return;
        }
        List<TeacherClass> beans = new ArrayList<>(classIds.size());
        for (Long classId : classIds) {
            TeacherClass bean = new TeacherClass();
            bean.setTeacherId(teacherId);
            bean.setClassId(classId);
            bean.setCreateTime(now);
            beans.add(bean);
        }
        teacherClassService.addBatch(beans);
    }

    /**
     * 重写教师院系关系
     */
    private void saveTeacherDepartments(Long teacherId, List<Long> departmentIds, Date now) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return;
        }
        List<Long> distinctIds = departmentIds.stream().distinct().collect(Collectors.toList());
        List<TeacherDepartment> beans = new ArrayList<>(distinctIds.size());
        for (Long departmentId : distinctIds) {
            TeacherDepartment bean = new TeacherDepartment();
            bean.setTeacherId(teacherId);
            bean.setDepartmentId(departmentId);
            bean.setCreateTime(now);
            beans.add(bean);
        }
        teacherDepartmentService.addBatch(beans);
    }

    private String joinClassIds(List<Long> classIds) {
        if (classIds == null || classIds.isEmpty()) {
            return null;
        }
        return classIds.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    /**
     * 取集合第一个值，用于兼容旧单值字段
     */
    private Long firstId(List<Long> ids) {
        return ids == null || ids.isEmpty() ? null : ids.get(0);
    }

    /**
     * 手机号为全库唯一索引，跨角色校验避免触发数据库唯一约束
     */
    private void checkPhoneUnique(String phone, Long excludeUserId) throws BusinessException {
        if (!StringUtils.hasText(phone)) {
            return;
        }
        SysUserQuery userQuery = new SysUserQuery();
        userQuery.setPhone(phone);
        List<SysUser> users = sysUserService.findListByParam(userQuery);
        for (SysUser user : users) {
            if (excludeUserId == null || !user.getUserId().equals(excludeUserId)) {
                throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "手机号已存在");
            }
        }
    }

    private Map<Long, SysUser> loadUserMap(List<Long> userIds) {
        return sysUserService.findListByUserIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getUserId, user -> user, (a, b) -> a));
    }

    private Map<Long, String> loadDepartmentNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Department department : departmentService.findListByParam(new DepartmentQuery())) {
            map.put(department.getDepartmentId(), department.getDepartmentName());
        }
        return map;
    }

    private Map<Long, String> loadClassNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (ClassInfo classInfo : classInfoService.findListByParam(new ClassInfoQuery())) {
            map.put(classInfo.getClassId(), classInfo.getClassName());
        }
        return map;
    }

    /**
     * 教师ID → 带班班级ID集合（按关联记录顺序）
     */
    private Map<Long, List<Long>> loadTeacherClassMap(List<Long> teacherIds) {
        Map<Long, List<Long>> map = new HashMap<>();
        if (teacherIds == null || teacherIds.isEmpty()) {
            return map;
        }
        TeacherClassQuery query = new TeacherClassQuery();
        query.setTeacherIds(teacherIds);
        query.setOrderBy("id asc");
        for (TeacherClass teacherClass : teacherClassService.findListByParam(query)) {
            map.computeIfAbsent(teacherClass.getTeacherId(), key -> new ArrayList<>()).add(teacherClass.getClassId());
        }
        return map;
    }

    /**
     * 教师ID → 所属院系ID集合（按关联记录顺序）
     */
    private Map<Long, List<Long>> loadTeacherDepartmentMap(List<Long> teacherIds) {
        Map<Long, List<Long>> map = new HashMap<>();
        if (teacherIds == null || teacherIds.isEmpty()) {
            return map;
        }
        TeacherDepartmentQuery query = new TeacherDepartmentQuery();
        query.setTeacherIds(teacherIds);
        query.setOrderBy("id asc");
        for (TeacherDepartment teacherDepartment : teacherDepartmentService.findListByParam(query)) {
            map.computeIfAbsent(teacherDepartment.getTeacherId(), key -> new ArrayList<>())
                    .add(teacherDepartment.getDepartmentId());
        }
        return map;
    }

    private TeacherVO convert(Teacher po, SysUser user, Map<Long, String> departmentNameMap,
                              Map<Long, String> classNameMap, Map<Long, List<Long>> teacherClassMap,
                              Map<Long, List<Long>> teacherDepartmentMap) {
        TeacherVO vo = new TeacherVO();
        BeanUtils.copyProperties(po, vo);
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setRealName(user.getRealName());
            vo.setGender(user.getGender());
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getEmail());
            vo.setStatus(user.getStatus());
            vo.setCreateTime(user.getCreateTime());
            vo.setUpdateTime(user.getUpdateTime());
        }
        List<Long> departmentIds = teacherDepartmentMap.getOrDefault(po.getUserId(), new ArrayList<>());
        // 旧数据没有关联记录时，回退到 teacher.department_id
        if (departmentIds.isEmpty() && po.getDepartmentId() != null) {
            departmentIds = new ArrayList<>();
            departmentIds.add(po.getDepartmentId());
        }
        vo.setDepartmentIds(departmentIds);
        vo.setDepartmentNames(departmentIds.stream()
                .map(departmentNameMap::get)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining("、")));
        List<Long> classIds = teacherClassMap.getOrDefault(po.getUserId(), new ArrayList<>());
        vo.setClassIds(classIds);
        vo.setClassNames(classIds.stream()
                .map(classNameMap::get)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining("、")));
        return vo;
    }
}
