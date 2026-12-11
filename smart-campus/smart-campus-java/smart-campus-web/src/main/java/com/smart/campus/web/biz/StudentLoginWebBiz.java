package com.smart.campus.web.biz;

import com.smart.campus.component.RedisComponent;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.enums.LoginTokenTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.PasswordUtils;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.StudentLoginDTO;
import com.smart.campus.web.entity.vo.StudentCaptchaVO;
import com.smart.campus.web.entity.vo.StudentLoginVO;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

/**
 * 学生登录业务编排
 * 账号支持登录账号、手机号或学号，密码使用统一 SHA-256 校验；
 * 登录成功生成 token 交由公共 Redis 组件写入缓存，请求头 studentToken 携带。
 */
@Service
public class StudentLoginWebBiz {

    /**
     * 角色类型：学生
     */
    private static final Integer ROLE_STUDENT = 3;

    /**
     * 验证码图片宽度
     */
    private static final int CAPTCHA_WIDTH = 130;

    /**
     * 验证码图片高度（与 el-input large 高度一致）
     */
    private static final int CAPTCHA_HEIGHT = 40;

    /**
     * 验证码字符个数
     */
    private static final int CAPTCHA_LENGTH = 4;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private RedisComponent redisComponent;

    /**
     * 生成图片验证码
     */
    public StudentCaptchaVO createCaptcha() {
        SpecCaptcha captcha = new SpecCaptcha(CAPTCHA_WIDTH, CAPTCHA_HEIGHT, CAPTCHA_LENGTH);
        captcha.setCharType(Captcha.TYPE_NUM_AND_UPPER);
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        redisComponent.saveCaptcha(captchaKey, captcha.text());

        StudentCaptchaVO vo = new StudentCaptchaVO();
        vo.setCaptchaKey(captchaKey);
        vo.setCaptchaImage(captcha.toBase64());
        return vo;
    }

    /**
     * 学生登录：登录账号 / 手机号 / 学号 + 密码，验证码一次性使用
     */
    public StudentLoginVO login(StudentLoginDTO dto) throws BusinessException {
        String captchaCode = redisComponent.getCaptcha(dto.getCaptchaKey());
        redisComponent.removeCaptcha(dto.getCaptchaKey());
        if (captchaCode == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "验证码已失效，请点击图片刷新");
        }
        if (!captchaCode.equalsIgnoreCase(dto.getCaptchaCode().trim())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "验证码错误");
        }

        if (!StringUtils.hasText(dto.getAccount()) || !StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请输入登录账号、手机号或学号及密码");
        }
        SysUser user = findByUsername(dto.getAccount());
        if (user == null) {
            user = findByPhone(dto.getAccount());
        }
        if (user == null) {
            user = findByStudentNo(dto.getAccount());
        }
        if (user == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "账号 / 手机号 / 学号或密码错误");
        }
        if (!ROLE_STUDENT.equals(user.getRoleType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "该账号不是学生账号");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "账号已被停用，请联系管理员");
        }
        if (!PasswordUtils.encrypt(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "账号 / 手机号 / 学号或密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        redisComponent.saveLoginToken(LoginTokenTypeEnum.STUDENT, token, user.getUserId());

        StudentLoginVO vo = buildLoginVO(user);
        vo.setToken(token);
        return vo;
    }

    /**
     * 获取当前登录学生信息（刷新页面后恢复登录态）
     */
    public StudentLoginVO getLoginInfo() throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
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
        return buildLoginVO(user);
    }

    /**
     * 退出登录：清除 token
     */
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            redisComponent.removeLoginToken(LoginTokenTypeEnum.STUDENT, token);
        }
    }

    /**
     * 组装学生基础信息（不含 token），登录与登录态恢复共用
     */
    private StudentLoginVO buildLoginVO(SysUser user) {
        StudentLoginVO vo = new StudentLoginVO();
        vo.setUserId(user.getUserId());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setGender(user.getGender());
        vo.setAvatar(user.getAvatar());

        Student student = studentService.getByUserId(user.getUserId());
        if (student != null) {
            vo.setStudentNo(student.getStudentNo());
            if (student.getClassId() != null) {
                ClassInfo classInfo = classInfoService.getByClassId(student.getClassId());
                if (classInfo != null) {
                    vo.setClassName(classInfo.getClassName());
                }
            }
        }
        return vo;
    }

    private SysUser findByUsername(String account) {
        return sysUserService.getByUsername(account);
    }

    private SysUser findByPhone(String account) {
        SysUserQuery query = new SysUserQuery();
        query.setPhone(account);
        query.setRoleType(ROLE_STUDENT);
        List<SysUser> users = sysUserService.findListByParam(query);
        return users.isEmpty() ? null : users.get(0);
    }

    private SysUser findByStudentNo(String account) {
        Student student = studentService.getByStudentNo(account);
        return student == null ? null : sysUserService.getByUserId(student.getUserId());
    }
}
