package com.smart.campus.web.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 学生登录入参
 * account 同时支持登录账号、手机号与学号。
 */
public class StudentLoginDTO {

    /**
     * 登录账号 / 手机号 / 学号
     */
    @NotBlank(message = "请输入登录账号、手机号或学号")
    private String account;

    /**
     * 登录密码
     */
    @NotBlank(message = "请输入登录密码")
    private String password;

    /**
     * 验证码唯一标识
     */
    @NotBlank(message = "验证码已失效，请点击图片刷新")
    private String captchaKey;

    /**
     * 验证码
     */
    @NotBlank(message = "请输入验证码")
    private String captchaCode;

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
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
