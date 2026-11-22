package com.smart.campus.admin.controller;

import com.smart.campus.admin.biz.AdminLoginBiz;
import com.smart.campus.admin.biz.AdminMenuBiz;
import com.smart.campus.admin.entity.dto.AdminLoginDTO;
import com.smart.campus.admin.entity.vo.AdminCaptchaVO;
import com.smart.campus.admin.entity.vo.AdminLoginVO;
import com.smart.campus.admin.entity.vo.AdminMenuResultVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理后台登录接口
 * 模块前缀 adminAuth：图片验证码 / 登录 / 退出登录。
 */
@RestController
@RequestMapping("/adminAuth")
@Validated
public class AdminAuthController extends ABaseController {

    @Resource
    private AdminLoginBiz adminLoginBiz;

    @Resource
    private AdminMenuBiz adminMenuBiz;

    /**
     * 获取图片验证码
     */
    @GetMapping("captcha")
    public ResponseVo<AdminCaptchaVO> captcha() {
        return getSuccessResponseVo(adminLoginBiz.createCaptcha());
    }

    /**
     * 管理后台登录
     */
    @PostMapping("login")
    public ResponseVo<AdminLoginVO> login(@RequestBody @Valid AdminLoginDTO bean) throws BusinessException {
        return getSuccessResponseVo(adminLoginBiz.login(bean));
    }

    /**
     * 当前登录用户可见菜单与权限编码
     */
    @GetMapping("menus")
    public ResponseVo<AdminMenuResultVO> menus() throws BusinessException {
        return getSuccessResponseVo(adminMenuBiz.getCurrentUserMenus());
    }

    /**
     * 退出登录
     */
    @PostMapping("logout")
    public ResponseVo<Void> logout(@RequestHeader(value = "adminToken", required = false) String token) {
        adminLoginBiz.logout(token);
        return getSuccessResponseVo(null);
    }
}
