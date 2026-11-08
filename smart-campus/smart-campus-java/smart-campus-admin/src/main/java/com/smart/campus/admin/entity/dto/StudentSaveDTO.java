package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 学生写操作入参（新增 / 修改 / 删除 / 详情共用）
 * userId 仅修改 / 删除 / 详情时必填；password 新增必填，修改留空表示不修改。
 */
public class StudentSaveDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 登录账号
     */
    @NotBlank(message = "登录账号不能为空")
    private String username;

    /**
     * 登录密码（新增必填，修改留空不修改）
     */
    private String password;

    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    private String studentNo;

    /**
     * 真实姓名
     */
    @NotBlank(message = "学生姓名不能为空")
    private String realName;

    /**
     * 性别：1男 2女 0未知
     */
    private Integer gender;

    /**
     * 所属班级ID
     */
    @NotNull(message = "所属班级不能为空")
    private Long classId;

    /**
     * 入学年份，如 2023
     */
    private String admissionYear;

    /**
     * 手机号（唯一，学生登录账号）
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号必须为11位数字")
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态：1正常 0停用
     */
    private Integer status;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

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

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getAdmissionYear() {
        return admissionYear;
    }

    public void setAdmissionYear(String admissionYear) {
        this.admissionYear = admissionYear;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
