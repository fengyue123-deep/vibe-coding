package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.StudentSaveDTO;
import com.smart.campus.admin.entity.vo.StudentVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.DepartmentService;
import com.smart.campus.service.MajorService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.PasswordUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生管理业务编排
 * sys_user（角色=学生）与 student 一对一，新增 / 修改 / 删除需两张表同步维护；
 * 姓名 / 状态筛选先查 sys_user 解析用户ID集合，院系 / 专业筛选先查 class_info 解析班级ID集合，
 * 最后用 IN 条件分页，保证分页结果准确。
 */
@Service
public class StudentAdminBiz {

    /**
     * 角色类型：学生
     */
    private static final Integer ROLE_STUDENT = 3;

    @Resource
    private StudentService studentService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private MajorService majorService;

    @Resource
    private DepartmentService departmentService;

    /**
     * 分页查询学生列表
     */
    public PaginationResultVo<StudentVO> loadDataList(StudentQuery query) {
        Integer pageNo = query.getPageNo() == null ? 1 : query.getPageNo();
        Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
        // 姓名 / 状态存在时先解析用户ID集合，查不到直接返回空页
        if (StringUtils.hasText(query.getRealNameFuzzy()) || query.getStatus() != null) {
            SysUserQuery userQuery = new SysUserQuery();
            userQuery.setRoleType(ROLE_STUDENT);
            userQuery.setRealNameFuzzy(query.getRealNameFuzzy());
            userQuery.setStatus(query.getStatus());
            List<SysUser> users = sysUserService.findListByParam(userQuery);
            if (users.isEmpty()) {
                return new PaginationResultVo<>(0, pageSize, pageNo, 0, new ArrayList<>());
            }
            query.setUserIds(users.stream().map(SysUser::getUserId).collect(Collectors.toList()));
        }
        // 院系 / 专业存在时先解析班级ID集合，查不到直接返回空页
        if (query.getDepartmentId() != null || query.getMajorId() != null) {
            ClassInfoQuery classQuery = new ClassInfoQuery();
            classQuery.setDepartmentId(query.getDepartmentId());
            classQuery.setMajorId(query.getMajorId());
            List<ClassInfo> classes = classInfoService.findListByParam(classQuery);
            if (classes.isEmpty()) {
                return new PaginationResultVo<>(0, pageSize, pageNo, 0, new ArrayList<>());
            }
            query.setClassIds(classes.stream().map(ClassInfo::getClassId).collect(Collectors.toList()));
        }
        if (query.getOrderBy() == null || query.getOrderBy().isEmpty()) {
            query.setOrderBy("user_id asc");
        }
        PaginationResultVo<Student> page = studentService.findListByPage(query);
        Map<Long, SysUser> userMap = loadUserMap(page.getList());
        Map<Long, ClassInfo> classMap = loadClassMap();
        Map<Long, String> majorNameMap = loadMajorNameMap();
        Map<Long, String> departmentNameMap = loadDepartmentNameMap();
        List<StudentVO> voList = page.getList().stream()
                .map(po -> convert(po, userMap.get(po.getUserId()), classMap, majorNameMap, departmentNameMap))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 新增学生（登录账号 / 学号 / 手机号唯一校验）
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(StudentSaveDTO dto) throws BusinessException {
        if (sysUserService.getByUsername(dto.getUsername()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "登录账号已存在");
        }
        if (studentService.getByStudentNo(dto.getStudentNo()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "学号已存在");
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
        user.setRoleType(ROLE_STUDENT);
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        user.setClassId(String.valueOf(dto.getClassId()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        user.setCreateTime(now);
        user.setUpdateTime(now);
        sysUserService.add(user);

        Student bean = new Student();
        bean.setUserId(user.getUserId());
        bean.setStudentNo(dto.getStudentNo());
        bean.setClassId(dto.getClassId());
        bean.setAdmissionYear(dto.getAdmissionYear());
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        studentService.add(bean);
    }

    /**
     * 修改学生（登录账号 / 学号 / 手机号唯一校验，排除自身；密码留空不修改）
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(StudentSaveDTO dto) throws BusinessException {
        SysUser existUser = sysUserService.getByUsername(dto.getUsername());
        if (existUser != null && !existUser.getUserId().equals(dto.getUserId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "登录账号已存在");
        }
        Student existStudent = studentService.getByStudentNo(dto.getStudentNo());
        if (existStudent != null && !existStudent.getUserId().equals(dto.getUserId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "学号已存在");
        }
        checkPhoneUnique(dto.getPhone(), dto.getUserId());
        Date now = new Date();
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender());
        user.setClassId(String.valueOf(dto.getClassId()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(PasswordUtils.encrypt(dto.getPassword()));
        }
        user.setUpdateTime(now);
        sysUserService.updateByUserId(user, dto.getUserId());

        Student bean = new Student();
        bean.setStudentNo(dto.getStudentNo());
        bean.setClassId(dto.getClassId());
        bean.setAdmissionYear(dto.getAdmissionYear());
        bean.setUpdateTime(now);
        studentService.updateByUserId(bean, dto.getUserId());
    }

    /**
     * 删除学生（先删学生信息，再删用户；满足外键顺序）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        studentService.deleteByUserId(userId);
        sysUserService.deleteByUserId(userId);
    }

    /**
     * 学生详情
     */
    public StudentVO detail(Long userId) {
        Student po = studentService.getByUserId(userId);
        if (po == null) {
            return null;
        }
        return convert(po, sysUserService.getByUserId(userId), loadClassMap(), loadMajorNameMap(), loadDepartmentNameMap());
    }

    /**
     * 手机号为全库唯一索引，暂不支持非学生角色复用同一手机号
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

    private Map<Long, SysUser> loadUserMap(List<Student> list) {
        List<Long> userIds = list.stream().map(Student::getUserId).collect(Collectors.toList());
        return sysUserService.findListByUserIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getUserId, user -> user, (a, b) -> a));
    }

    private Map<Long, ClassInfo> loadClassMap() {
        Map<Long, ClassInfo> map = new HashMap<>();
        for (ClassInfo classInfo : classInfoService.findListByParam(new ClassInfoQuery())) {
            map.put(classInfo.getClassId(), classInfo);
        }
        return map;
    }

    private Map<Long, String> loadMajorNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Major major : majorService.findListByParam(new MajorQuery())) {
            map.put(major.getMajorId(), major.getMajorName());
        }
        return map;
    }

    private Map<Long, String> loadDepartmentNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Department department : departmentService.findListByParam(new DepartmentQuery())) {
            map.put(department.getDepartmentId(), department.getDepartmentName());
        }
        return map;
    }

    private StudentVO convert(Student po, SysUser user, Map<Long, ClassInfo> classMap,
                              Map<Long, String> majorNameMap, Map<Long, String> departmentNameMap) {
        StudentVO vo = new StudentVO();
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
        ClassInfo classInfo = po.getClassId() == null ? null : classMap.get(po.getClassId());
        if (classInfo != null) {
            vo.setClassName(classInfo.getClassName());
            vo.setMajorId(classInfo.getMajorId());
            vo.setMajorName(classInfo.getMajorId() == null ? null : majorNameMap.get(classInfo.getMajorId()));
            vo.setDepartmentId(classInfo.getDepartmentId());
            vo.setDepartmentName(classInfo.getDepartmentId() == null ? null : departmentNameMap.get(classInfo.getDepartmentId()));
        }
        return vo;
    }
}
