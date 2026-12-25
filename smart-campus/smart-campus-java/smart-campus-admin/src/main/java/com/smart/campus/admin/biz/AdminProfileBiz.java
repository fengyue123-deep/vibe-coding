package com.smart.campus.admin.biz;

import com.smart.campus.admin.component.AdminAvatarStorageComponent;
import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.AdminPasswordUpdateDTO;
import com.smart.campus.admin.entity.dto.AdminProfileUpdateDTO;
import com.smart.campus.admin.entity.vo.AdminAvatarVO;
import com.smart.campus.admin.entity.vo.AdminProfileVO;
import com.smart.campus.admin.entity.vo.AvatarFileAdminVO;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.po.Teacher;
import com.smart.campus.entity.po.TeacherDepartment;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.query.TeacherDepartmentQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.DepartmentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.service.TeacherDepartmentService;
import com.smart.campus.service.TeacherService;
import com.smart.campus.utils.PasswordUtils;
import jakarta.annotation.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端个人中心业务编排
 * 个人资料（姓名 / 性别 / 手机号 / 邮箱）、教师岗位信息、登录密码修改与头像上传；
 * 全部操作以当前登录的管理员 / 教师为准。
 */
@Service
public class AdminProfileBiz {

    /**
     * 允许访问管理后台的角色：1管理员 2教师
     */
    private static final Set<Integer> ADMIN_ROLE_TYPES = Set.of(1, 2);

    /**
     * 角色类型：管理员
     */
    private static final Integer ROLE_ADMIN = 1;

    /**
     * 角色类型：教师
     */
    private static final Integer ROLE_TEACHER = 2;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private TeacherService teacherService;

    @Resource
    private TeacherDepartmentService teacherDepartmentService;

    @Resource
    private DepartmentService departmentService;

    @Resource
    private AdminAvatarStorageComponent avatarStorageComponent;

    /**
     * 当前登录用户的个人中心资料
     */
    public AdminProfileVO getProfile() throws BusinessException {
        Long userId = AdminLoginContext.getUserId();
        SysUser user = requireLoginUser(userId);

        AdminProfileVO vo = new AdminProfileVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setRoleType(user.getRoleType());
        vo.setRoleName(ROLE_ADMIN.equals(user.getRoleType()) ? "管理员" : "教师");
        vo.setCreateTime(user.getCreateTime());

        if (ROLE_TEACHER.equals(user.getRoleType())) {
            Teacher teacher = teacherService.getByUserId(userId);
            if (teacher != null) {
                vo.setTeacherNo(teacher.getTeacherNo());
                vo.setTitle(teacher.getTitle());
                vo.setEntryDate(teacher.getEntryDate());
                vo.setDepartmentName(resolveDepartmentNames(teacher, userId));
            }
        }
        return vo;
    }

    /**
     * 修改个人资料：姓名 / 性别 / 手机号 / 邮箱（手机号需全局唯一）
     */
    public void updateProfile(AdminProfileUpdateDTO dto) throws BusinessException {
        Long userId = AdminLoginContext.getUserId();
        requireLoginUser(userId);

        String realName = dto.getRealName().trim();
        String phone = dto.getPhone().trim();
        String email = dto.getEmail() == null ? "" : dto.getEmail().trim();

        SysUserQuery phoneQuery = new SysUserQuery();
        phoneQuery.setPhone(phone);
        List<SysUser> samePhoneUsers = sysUserService.findListByParam(phoneQuery);
        boolean phoneOccupied = samePhoneUsers.stream()
                .anyMatch(item -> !userId.equals(item.getUserId()));
        if (phoneOccupied) {
            throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "该手机号已被其他账号使用");
        }

        SysUser update = new SysUser();
        update.setRealName(realName);
        update.setGender(dto.getGender());
        update.setPhone(phone);
        update.setEmail(email);
        sysUserService.updateByUserId(update, userId);
    }

    /**
     * 修改登录密码：校验原密码，新密码不得与原密码相同
     */
    public void updatePassword(AdminPasswordUpdateDTO dto) throws BusinessException {
        Long userId = AdminLoginContext.getUserId();
        SysUser user = requireLoginUser(userId);

        String oldEncrypted = PasswordUtils.encrypt(dto.getOldPassword());
        if (!oldEncrypted.equals(user.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "原密码不正确");
        }
        String newEncrypted = PasswordUtils.encrypt(dto.getNewPassword());
        if (newEncrypted.equals(user.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "新密码不能与原密码相同");
        }

        SysUser update = new SysUser();
        update.setPassword(newEncrypted);
        sysUserService.updateByUserId(update, userId);
    }

    /**
     * 上传头像：保存图片文件到头像目录并更新 sys_user.avatar，删除旧头像
     */
    public AdminAvatarVO uploadAvatar(MultipartFile file) throws BusinessException {
        Long userId = AdminLoginContext.getUserId();
        SysUser user = requireLoginUser(userId);

        String fileName = avatarStorageComponent.storeAvatar(file);
        SysUser update = new SysUser();
        update.setAvatar(fileName);
        sysUserService.updateByUserId(update, userId);

        String oldAvatar = user.getAvatar();
        if (StringUtils.hasText(oldAvatar) && !oldAvatar.equals(fileName)) {
            avatarStorageComponent.deleteAvatar(oldAvatar);
        }

        AdminAvatarVO vo = new AdminAvatarVO();
        vo.setAvatar(fileName);
        return vo;
    }

    /**
     * 读取头像图片文件（供前端 el-avatar 直接加载）
     */
    public AvatarFileAdminVO getAvatarFile(String fileName) throws BusinessException {
        Path path = avatarStorageComponent.resolveAvatar(fileName);
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "头像不存在");
        }
        return new AvatarFileAdminVO(new FileSystemResource(path), fileName,
                avatarStorageComponent.resolveContentType(fileName));
    }

    /**
     * 校验当前登录用户为管理员或教师且账号正常
     */
    private SysUser requireLoginUser(Long userId) throws BusinessException {
        if (userId == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "请先登录");
        }
        SysUser user = sysUserService.getByUserId(userId);
        if (user == null || !ADMIN_ROLE_TYPES.contains(user.getRoleType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "登录已失效，请重新登录");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "账号已被停用，请联系管理员");
        }
        return user;
    }

    /**
     * 教师所属院系名称：优先取 teacher_department 关联，旧数据回退到 teacher.department_id
     */
    private String resolveDepartmentNames(Teacher teacher, Long userId) {
        TeacherDepartmentQuery departmentQuery = new TeacherDepartmentQuery();
        departmentQuery.setTeacherId(userId);
        departmentQuery.setOrderBy("id asc");
        List<Long> departmentIds = teacherDepartmentService.findListByParam(departmentQuery).stream()
                .map(TeacherDepartment::getDepartmentId)
                .collect(Collectors.toList());
        if (departmentIds.isEmpty() && teacher.getDepartmentId() != null) {
            departmentIds = new ArrayList<>();
            departmentIds.add(teacher.getDepartmentId());
        }
        if (departmentIds.isEmpty()) {
            return "";
        }
        Map<Long, String> departmentNameMap = new HashMap<>();
        for (Department department : departmentService.findListByParam(new DepartmentQuery())) {
            departmentNameMap.put(department.getDepartmentId(), department.getDepartmentName());
        }
        return departmentIds.stream()
                .map(departmentNameMap::get)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.joining("、"));
    }
}
