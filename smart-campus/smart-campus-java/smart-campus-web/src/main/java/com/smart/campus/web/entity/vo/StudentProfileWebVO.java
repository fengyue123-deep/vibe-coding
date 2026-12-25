package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生端个人中心视图对象
 * 包含基本信息、学籍信息（院系 / 专业 / 班级 / 入学年份）与学习成就统计。
 */
public class StudentProfileWebVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 登录账号
     */
    private String username;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别：1男 2女 0未知
     */
    private Integer gender;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像文件名（通过 /studentProfile/avatar/{fileName} 访问）
     */
    private String avatar;

    /**
     * 院系名称
     */
    private String departmentName;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 入学年份
     */
    private String admissionYear;

    /**
     * 账号创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 连续学习天数
     */
    private Integer continuousDays;

    /**
     * 累计学习天数
     */
    private Integer totalStudyDays;

    /**
     * 已完成课程数
     */
    private Integer completedCourseCount;

    /**
     * 累计学习时长（小时，保留 1 位小数）
     */
    private BigDecimal totalLearnHours;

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

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getAdmissionYear() {
        return admissionYear;
    }

    public void setAdmissionYear(String admissionYear) {
        this.admissionYear = admissionYear;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getContinuousDays() {
        return continuousDays;
    }

    public void setContinuousDays(Integer continuousDays) {
        this.continuousDays = continuousDays;
    }

    public Integer getTotalStudyDays() {
        return totalStudyDays;
    }

    public void setTotalStudyDays(Integer totalStudyDays) {
        this.totalStudyDays = totalStudyDays;
    }

    public Integer getCompletedCourseCount() {
        return completedCourseCount;
    }

    public void setCompletedCourseCount(Integer completedCourseCount) {
        this.completedCourseCount = completedCourseCount;
    }

    public BigDecimal getTotalLearnHours() {
        return totalLearnHours;
    }

    public void setTotalLearnHours(BigDecimal totalLearnHours) {
        this.totalLearnHours = totalLearnHours;
    }
}
