package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.StudentLoginWebBiz;
import com.smart.campus.web.entity.dto.StudentLoginDTO;
import com.smart.campus.web.entity.vo.StudentCaptchaVO;
import com.smart.campus.web.entity.vo.StudentLoginVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 学生登录接口
 * 模块前缀 studentAuth：图片验证码 / 登录 / 当前登录信息 / 退出登录。
 */
@RestController
@RequestMapping("/studentAuth")
@Validated
public class StudentAuthController extends ABaseController {

    @Resource
    private StudentLoginWebBiz studentLoginWebBiz;

    /**
     * 获取图片验证码
     */
    @GetMapping("captcha")
    public ResponseVo<StudentCaptchaVO> captcha() {
        return getSuccessResponseVo(studentLoginWebBiz.createCaptcha());
    }

    /**
     * 学生登录（账号支持登录账号、手机号或学号）
     */
    @PostMapping("login")
    public ResponseVo<StudentLoginVO> login(@RequestBody @Valid StudentLoginDTO bean) throws BusinessException {
        return getSuccessResponseVo(studentLoginWebBiz.login(bean));
    }

    /**
     * 获取当前登录学生信息（刷新页面后恢复登录态）
     */
    @GetMapping("getLoginInfo")
    public ResponseVo<StudentLoginVO> getLoginInfo() throws BusinessException {
        return getSuccessResponseVo(studentLoginWebBiz.getLoginInfo());
    }

    /**
     * 退出登录
     */
    @PostMapping("logout")
    public ResponseVo<Void> logout(@RequestHeader(value = "studentToken", required = false) String token) {
        studentLoginWebBiz.logout(token);
        return getSuccessResponseVo(null);
    }
}
