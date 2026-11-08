package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 管理后台登录入参
 */
public class AdminLoginDTO {

    /**
     * 登录账号：用户名、手机号或工号
     */
    @NotBlank(message = "请输入用户名、手机号或工号")
    private String username;

    /**
     * 登录密码
     */
    @NotBlank(message = "请输入登录密码")
    private String password;

    /**
     * 验证码标识
     */
    @NotBlank(message = "验证码已失效，请刷新")
    private String captchaKey;

    /**
     * 验证码
     */
    @NotBlank(message = "请输入验证码")
    private String captchaCode;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCaptchaKey() {
        return captchaKey;
    }

    public void setCaptchaKey(String captchaKey) {
        this.captchaKey = captchaKey;
    }

    public String getCaptchaCode() {
        return captchaCode;
    }

    public void setCaptchaCode(String captchaCode) {
        this.captchaCode = captchaCode;
    }
}
