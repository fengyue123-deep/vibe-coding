package com.smart.campus.web.biz;

import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.StudentCourseProgressQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.DepartmentService;
import com.smart.campus.service.MajorService;
import com.smart.campus.service.StudentCourseProgressService;
import com.smart.campus.service.StudentLearnLogService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.PasswordUtils;
import com.smart.campus.web.component.AvatarStorageComponent;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.StudentPasswordUpdateWebDTO;
import com.smart.campus.web.entity.dto.StudentProfileUpdateWebDTO;
import com.smart.campus.web.entity.vo.ResourceFileWebVO;
import com.smart.campus.web.entity.vo.StudentAvatarWebVO;
import com.smart.campus.web.entity.vo.StudentProfileWebVO;
import jakarta.annotation.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 学生端个人中心业务编排
 * 个人资料（姓名 / 性别 / 手机号 / 邮箱）、学籍信息（院系 / 专业 / 班级 / 入学年份）、
 * 学习成就统计、登录密码修改与头像上传；全部操作以当前登录学生为准。
 */
@Service
public class StudentProfileWebBiz {

    /**
     * 角色类型：学生
     */
    private static final Integer ROLE_STUDENT = 3;

    /**
     * 满进度
     */
    private static final BigDecimal FULL_PROGRESS = BigDecimal.valueOf(100);

    /**
     * 学习时长换算小时保留 1 位小数
     */
    private static final int SCALE_HOURS = 1;

    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private MajorService majorService;

    @Resource
    private DepartmentService departmentService;

    @Resource
    private StudentCourseProgressService studentCourseProgressService;

    @Resource
    private StudentLearnLogService studentLearnLogService;

    @Resource
    private AvatarStorageComponent avatarStorageComponent;

    /**
     * 当前学生的个人中心资料：基本信息 + 学籍信息 + 学习成就统计
     */
    public StudentProfileWebVO getProfile() throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        SysUser user = requireCurrentStudent(userId);

        StudentProfileWebVO vo = new StudentProfileWebVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setCreateTime(user.getCreateTime());

        // 学籍信息：学生 → 班级 → 专业 / 院系
        Student student = studentService.getByUserId(userId);
        if (student != null) {
            vo.setStudentNo(student.getStudentNo());
            vo.setAdmissionYear(student.getAdmissionYear());
            if (student.getClassId() != null) {
                ClassInfo classInfo = classInfoService.getByClassId(student.getClassId());
                if (classInfo != null) {
                    vo.setClassName(classInfo.getClassName());
                    if (classInfo.getMajorId() != null) {
                        Major major = majorService.getByMajorId(classInfo.getMajorId());
                        if (major != null) {
                            vo.setMajorName(major.getMajorName());
                        }
                    }
                    if (classInfo.getDepartmentId() != null) {
                        Department department = departmentService.getByDepartmentId(classInfo.getDepartmentId());
                        if (department != null) {
                            vo.setDepartmentName(department.getDepartmentName());
                        }
                    }
                }
            }
        }

        fillAchievements(vo, userId);
        return vo;
    }

    /**
     * 修改个人资料：姓名 / 性别 / 手机号 / 邮箱（手机号需全局唯一）
     */
    public void updateProfile(StudentProfileUpdateWebDTO dto) throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        requireCurrentStudent(userId);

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
    public void updatePassword(StudentPasswordUpdateWebDTO dto) throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        SysUser user = requireCurrentStudent(userId);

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
    public StudentAvatarWebVO uploadAvatar(MultipartFile file) throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        SysUser user = requireCurrentStudent(userId);

        String fileName = avatarStorageComponent.storeAvatar(file);
        SysUser update = new SysUser();
        update.setAvatar(fileName);
        sysUserService.updateByUserId(update, userId);

        String oldAvatar = user.getAvatar();
        if (StringUtils.hasText(oldAvatar) && !oldAvatar.equals(fileName)) {
            avatarStorageComponent.deleteAvatar(oldAvatar);
        }

        StudentAvatarWebVO vo = new StudentAvatarWebVO();
        vo.setAvatar(fileName);
        return vo;
    }

    /**
     * 读取头像图片文件（供前端 el-avatar 直接加载）
     */
    public ResourceFileWebVO getAvatarFile(String fileName) throws BusinessException {
        Path path = avatarStorageComponent.resolveAvatar(fileName);
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "头像不存在");
        }
        return new ResourceFileWebVO(new FileSystemResource(path), fileName,
                avatarStorageComponent.resolveContentType(fileName));
    }

    /**
     * 校验当前登录用户为学生且账号正常
     */
    private SysUser requireCurrentStudent(Long userId) throws BusinessException {
        if (userId == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "请先登录");
        }
        SysUser user = sysUserService.getByUserId(userId);
        if (user == null || !ROLE_STUDENT.equals(user.getRoleType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "登录已失效，请重新登录");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "账号已被停用，请联系管理员");
        }
        return user;
    }

    /**
     * 学习成就统计：连续学习天数、累计学习天数、已完成课程数、累计学习时长
     */
    private void fillAchievements(StudentProfileWebVO vo, Long userId) {
        StudentCourseProgressQuery progressQuery = new StudentCourseProgressQuery();
        progressQuery.setStudentId(userId);
        List<StudentCourseProgress> progressList = studentCourseProgressService.findListByParam(progressQuery);

        int totalLearnSeconds = progressList.stream()
                .mapToInt(item -> item.getLearnSeconds() == null ? 0 : item.getLearnSeconds())
                .sum();
        int completedCourseCount = (int) progressList.stream()
                .filter(item -> item.getProgress() != null && item.getProgress().compareTo(FULL_PROGRESS) >= 0)
                .count();
        vo.setCompletedCourseCount(completedCourseCount);
        vo.setTotalLearnHours(calcLearnHours(totalLearnSeconds));

        Set<String> dateSet = new HashSet<>(studentLearnLogService.findLearnDates(userId));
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
     * 学习时长换算为小时，保留 1 位小数
     */
    private BigDecimal calcLearnHours(int learnSeconds) {
        if (learnSeconds <= 0) {
            return BigDecimal.ZERO.setScale(SCALE_HOURS, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(learnSeconds)
                .divide(BigDecimal.valueOf(3600), SCALE_HOURS, RoundingMode.HALF_UP);
    }
}
