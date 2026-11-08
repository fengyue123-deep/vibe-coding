package com.smart.campus.web.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 学生登录入参
 * account 同时支持手机号与学号。
 */
public class StudentLoginDTO {

    /**
     * 手机号或学号
     */
    @NotBlank(message = "请输入手机号或学号")
    private String account;

    /**
     * 登录密码
     */
    @NotBlank(message = "请输入登录密码")
    private String password;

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
}
