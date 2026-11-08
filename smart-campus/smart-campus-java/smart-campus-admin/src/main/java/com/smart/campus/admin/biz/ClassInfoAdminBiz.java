package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.ClassInfoSaveDTO;
import com.smart.campus.admin.entity.vo.ClassInfoVO;
import com.smart.campus.admin.entity.vo.ClassOptionVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.query.TeacherClassQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.DepartmentService;
import com.smart.campus.service.MajorService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.service.TeacherClassService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 班级管理业务编排
 * 负责班级编码唯一性校验、PO 转 VO（关联院系 / 专业 / 班主任 / 班长名称）、
 * 删除前置校验以及表单下拉选项组装。
 */
@Service
public class ClassInfoAdminBiz {

    /**
     * 角色类型：教师
     */
    private static final Integer ROLE_TEACHER = 2;

    /**
     * 角色类型：学生
     */
    private static final Integer ROLE_STUDENT = 3;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private DepartmentService departmentService;

    @Resource
    private MajorService majorService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private TeacherClassService teacherClassService;

    /**
     * 分页查询班级列表
     */
    public PaginationResultVo<ClassInfoVO> loadDataList(ClassInfoQuery query) {
        if (query.getOrderBy() == null || query.getOrderBy().isEmpty()) {
            query.setOrderBy("sort asc, class_id asc");
        }
        PaginationResultVo<ClassInfo> page = classInfoService.findListByPage(query);
        // 一次取回院系 / 专业名称映射，避免逐行查询（N+1）
        Map<Long, String> departmentNameMap = loadDepartmentNameMap();
        Map<Long, String> majorNameMap = loadMajorNameMap();
        Map<Long, String> userNameMap = loadUserNameMap(page.getList());
        List<ClassInfoVO> voList = page.getList().stream()
                .map(po -> convert(po, departmentNameMap, majorNameMap, userNameMap))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 新增班级（编码唯一校验）
     */
    public void add(ClassInfoSaveDTO dto) throws BusinessException {
        if (classInfoService.getByClassCode(dto.getClassCode()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601);
        }
        ClassInfo bean = new ClassInfo();
        BeanUtils.copyProperties(dto, bean);
        Date now = new Date();
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        if (bean.getStatus() == null) {
            bean.setStatus(1);
        }
        // 表单不维护排序，新增默认排在末尾（当前总数 + 1）
        if (bean.getSort() == null) {
            Integer count = classInfoService.findCountByParam(new ClassInfoQuery());
            bean.setSort(count == null ? 1 : count + 1);
        }
        classInfoService.add(bean);
    }

    /**
     * 修改班级（编码唯一校验，排除自身）
     */
    public void update(ClassInfoSaveDTO dto) throws BusinessException {
        ClassInfo exist = classInfoService.getByClassCode(dto.getClassCode());
        if (exist != null && !exist.getClassId().equals(dto.getClassId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601);
        }
        ClassInfo bean = new ClassInfo();
        BeanUtils.copyProperties(dto, bean);
        bean.setUpdateTime(new Date());
        classInfoService.updateByClassId(bean, dto.getClassId());
    }

    /**
     * 删除班级（存在学生或已关联教师时禁止删除）
     */
    public void delete(Long classId) throws BusinessException {
        StudentQuery studentQuery = new StudentQuery();
        studentQuery.setClassId(classId);
        Integer studentCount = studentService.findCountByParam(studentQuery);
        if (studentCount != null && studentCount > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "该班级下存在学生，无法删除");
        }
        TeacherClassQuery teacherClassQuery = new TeacherClassQuery();
        teacherClassQuery.setClassId(classId);
        Integer teacherCount = teacherClassService.findCountByParam(teacherClassQuery);
        if (teacherCount != null && teacherCount > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "该班级已关联教师，无法删除");
        }
        classInfoService.deleteByClassId(classId);
    }

    /**
     * 班级详情
     */
    public ClassInfoVO detail(Long classId) {
        ClassInfo po = classInfoService.getByClassId(classId);
        if (po == null) {
            return null;
        }
        ClassInfoVO vo = new ClassInfoVO();
        BeanUtils.copyProperties(po, vo);
        if (po.getDepartmentId() != null) {
            Department department = departmentService.getByDepartmentId(po.getDepartmentId());
            vo.setDepartmentName(department == null ? null : department.getDepartmentName());
        }
        if (po.getMajorId() != null) {
            Major major = majorService.getByMajorId(po.getMajorId());
            vo.setMajorName(major == null ? null : major.getMajorName());
        }
        if (po.getHeadTeacherId() != null) {
            SysUser headTeacher = sysUserService.getByUserId(po.getHeadTeacherId());
            vo.setHeadTeacherName(headTeacher == null ? null : headTeacher.getRealName());
        }
        if (po.getMonitorId() != null) {
            SysUser monitor = sysUserService.getByUserId(po.getMonitorId());
            vo.setMonitorName(monitor == null ? null : monitor.getRealName());
        }
        return vo;
    }

    /**
     * 拖拽排序：按传入顺序从 1 递增重写 sort，一次事务批量提交
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveSort(List<Long> classIds) {
        if (classIds == null || classIds.isEmpty()) {
            return;
        }
        List<ClassInfo> beans = new ArrayList<>(classIds.size());
        int sort = 1;
        for (Long classId : classIds) {
            ClassInfo bean = new ClassInfo();
            bean.setClassId(classId);
            bean.setSort(sort++);
            beans.add(bean);
        }
        classInfoService.updateSortBatch(beans);
    }

    /**
     * 专业下拉选项（可按院系过滤，仅启用状态）
     */
    public List<ClassOptionVO> getMajorOptions(Long departmentId) {
        MajorQuery query = new MajorQuery();
        query.setStatus(1);
        query.setDepartmentId(departmentId);
        query.setOrderBy("sort asc, major_id asc");
        return majorService.findListByParam(query).stream()
                .map(major -> new ClassOptionVO(major.getMajorId(), major.getMajorName()))
                .collect(Collectors.toList());
    }

    /**
     * 班级下拉选项（启用状态，供学生 / 教师表单复用）
     */
    public List<ClassOptionVO> getClassOptions() {
        ClassInfoQuery query = new ClassInfoQuery();
        query.setStatus(1);
        query.setOrderBy("sort asc, class_id asc");
        return classInfoService.findListByParam(query).stream()
                .map(classInfo -> new ClassOptionVO(classInfo.getClassId(), classInfo.getClassName()))
                .collect(Collectors.toList());
    }

    /**
     * 班主任下拉选项（启用状态的教师）
     */
    public List<ClassOptionVO> getTeacherOptions() {
        SysUserQuery query = new SysUserQuery();
        query.setRoleType(ROLE_TEACHER);
        query.setStatus(1);
        return sysUserService.findListByParam(query).stream()
                .map(user -> new ClassOptionVO(user.getUserId(), user.getRealName()))
                .collect(Collectors.toList());
    }

    /**
     * 班长下拉选项（启用状态的学生）
     */
    public List<ClassOptionVO> getStudentOptions() {
        SysUserQuery query = new SysUserQuery();
        query.setRoleType(ROLE_STUDENT);
        query.setStatus(1);
        return sysUserService.findListByParam(query).stream()
                .map(user -> new ClassOptionVO(user.getUserId(), user.getRealName()))
                .collect(Collectors.toList());
    }

    /**
     * 院系ID → 院系名称 映射
     */
    private Map<Long, String> loadDepartmentNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Department department : departmentService.findListByParam(new DepartmentQuery())) {
            map.put(department.getDepartmentId(), department.getDepartmentName());
        }
        return map;
    }

    /**
     * 专业ID → 专业名称 映射
     */
    private Map<Long, String> loadMajorNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Major major : majorService.findListByParam(new MajorQuery())) {
            map.put(major.getMajorId(), major.getMajorName());
        }
        return map;
    }

    /**
     * 班主任 / 班长用户ID → 姓名 映射（当前页去重后批量查询）
     */
    private Map<Long, String> loadUserNameMap(List<ClassInfo> list) {
        Set<Long> userIds = list.stream()
                .flatMap(po -> java.util.stream.Stream.of(po.getHeadTeacherId(), po.getMonitorId()))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> map = new HashMap<>();
        for (SysUser user : sysUserService.findListByUserIds(new java.util.ArrayList<>(userIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    private ClassInfoVO convert(ClassInfo po,
                                Map<Long, String> departmentNameMap,
                                Map<Long, String> majorNameMap,
                                Map<Long, String> userNameMap) {
        ClassInfoVO vo = new ClassInfoVO();
        BeanUtils.copyProperties(po, vo);
        vo.setDepartmentName(po.getDepartmentId() == null ? null : departmentNameMap.get(po.getDepartmentId()));
        vo.setMajorName(po.getMajorId() == null ? null : majorNameMap.get(po.getMajorId()));
        vo.setHeadTeacherName(po.getHeadTeacherId() == null ? null : userNameMap.get(po.getHeadTeacherId()));
        vo.setMonitorName(po.getMonitorId() == null ? null : userNameMap.get(po.getMonitorId()));
        return vo;
    }
}
