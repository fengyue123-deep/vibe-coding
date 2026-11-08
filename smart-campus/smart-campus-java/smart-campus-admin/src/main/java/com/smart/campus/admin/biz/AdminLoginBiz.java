package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.AdminLoginDTO;
import com.smart.campus.admin.entity.vo.AdminCaptchaVO;
import com.smart.campus.admin.entity.vo.AdminLoginVO;
import com.smart.campus.component.RedisComponent;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.po.Teacher;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.enums.LoginTokenTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.SysUserService;
import com.smart.campus.service.TeacherService;
import com.smart.campus.utils.PasswordUtils;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 管理后台登录业务编排
 * 图片验证码使用 easy-captcha 生成，验证码与 token 均落 Redis；
 * 管理端 token 走请求头 adminToken，与用户端 studentToken 完全隔离。
 */
@Service
public class AdminLoginBiz {

    /**
     * 允许登录管理后台的角色：1管理员 2教师
     */
    private static final Set<Integer> ADMIN_ROLE_TYPES = Set.of(1, 2);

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
    private TeacherService teacherService;

    @Resource
    private RedisComponent redisComponent;

    /**
     * 生成图片验证码
     */
    public AdminCaptchaVO createCaptcha() {
        SpecCaptcha captcha = new SpecCaptcha(CAPTCHA_WIDTH, CAPTCHA_HEIGHT, CAPTCHA_LENGTH);
        captcha.setCharType(Captcha.TYPE_NUM_AND_UPPER);
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        redisComponent.saveCaptcha(captchaKey, captcha.text());

        AdminCaptchaVO vo = new AdminCaptchaVO();
        vo.setCaptchaKey(captchaKey);
        vo.setCaptchaImage(captcha.toBase64());
        return vo;
    }

    /**
     * 账号密码登录（验证码一次性使用）
     */
    public AdminLoginVO login(AdminLoginDTO dto) throws BusinessException {
        String captchaCode = redisComponent.getCaptcha(dto.getCaptchaKey());
        redisComponent.removeCaptcha(dto.getCaptchaKey());
        if (captchaCode == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "验证码已失效，请点击图片刷新");
        }
        if (!captchaCode.equalsIgnoreCase(dto.getCaptchaCode().trim())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "验证码错误");
        }

        SysUser user = findLoginUser(dto.getUsername().trim());
        if (user == null || !PasswordUtils.encrypt(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "用户名 / 手机号 / 工号或密码错误");
        }
        if (!ADMIN_ROLE_TYPES.contains(user.getRoleType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "该账号无权登录管理后台");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "账号已被停用，请联系管理员");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        redisComponent.saveLoginToken(LoginTokenTypeEnum.ADMIN, token, user.getUserId());

        AdminLoginVO vo = new AdminLoginVO();
        vo.setToken(token);
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleType(user.getRoleType());
        vo.setGender(user.getGender());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        return vo;
    }

    /**
     * 退出登录：清除 Redis 中的 token
     */
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            redisComponent.removeLoginToken(LoginTokenTypeEnum.ADMIN, token);
        }
    }

    /**
     * 按用户名、手机号或工号查找登录账号（按用户名 → 手机号 → 工号顺序匹配）
     */
    private SysUser findLoginUser(String account) {
        SysUser user = sysUserService.getByUsername(account);
        if (user != null) {
            return user;
        }
        SysUserQuery query = new SysUserQuery();
        query.setPhone(account);
        List<SysUser> users = sysUserService.findListByParam(query);
        if (!users.isEmpty()) {
            return users.get(0);
        }
        Teacher teacher = teacherService.getByTeacherNo(account);
        return teacher == null ? null : sysUserService.getByUserId(teacher.getUserId());
    }
}
