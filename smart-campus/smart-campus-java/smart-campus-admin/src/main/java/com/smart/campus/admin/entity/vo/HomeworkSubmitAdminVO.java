package com.smart.campus.admin.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 课后习题学生提交情况视图（管理端批改列表）
 * 列表覆盖课程班级下所有学生，未提交学生 submitId 为空、status=0。
 */
public class HomeworkSubmitAdminVO {

    /**
     * 提交ID（未提交为空）
     */
    private String submitId;

    /**
     * 学生ID（student.user_id）
     */
    private Long studentId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 提交状态：0未提交 1待批阅 2批阅完成
     */
    private Integer status;

    /**
     * 提交时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;

    /**
     * 试卷总分
     */
    private BigDecimal totalScore;

    /**
     * 客观题得分
     */
    private BigDecimal objectiveScore;

    /**
     * 主观题得分
     */
    private BigDecimal subjectiveScore;

    /**
     * 最终得分
     */
    private BigDecimal score;

    /**
     * 及格分（0表示不设）
     */
    private BigDecimal passScore;

    /**
     * 是否及格：1及格 0不及格（批阅完成前为 null）
     */
    private Integer isPass;

    /**
     * 客观题答对题数
     */
    private Integer correctCount;

    /**
     * 客观题答错题数
     */
    private Integer wrongCount;

    /**
     * 简答题总数
     */
    private Integer subjectiveTotal;

    /**
     * 未批阅简答题数
     */
    private Integer subjectivePending;

    public String getSubmitId() {
        return submitId;
    }

    public void setSubmitId(String submitId) {
        this.submitId = submitId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getObjectiveScore() {
        return objectiveScore;
    }

    public void setObjectiveScore(BigDecimal objectiveScore) {
        this.objectiveScore = objectiveScore;
    }

    public BigDecimal getSubjectiveScore() {
        return subjectiveScore;
    }

    public void setSubjectiveScore(BigDecimal subjectiveScore) {
        this.subjectiveScore = subjectiveScore;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public BigDecimal getPassScore() {
        return passScore;
    }

    public void setPassScore(BigDecimal passScore) {
        this.passScore = passScore;
    }

    public Integer getIsPass() {
        return isPass;
    }

    public void setIsPass(Integer isPass) {
        this.isPass = isPass;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getWrongCount() {
        return wrongCount;
    }

    public void setWrongCount(Integer wrongCount) {
        this.wrongCount = wrongCount;
    }

    public Integer getSubjectiveTotal() {
        return subjectiveTotal;
    }

    public void setSubjectiveTotal(Integer subjectiveTotal) {
        this.subjectiveTotal = subjectiveTotal;
    }

    public Integer getSubjectivePending() {
        return subjectivePending;
    }

    public void setSubjectivePending(Integer subjectivePending) {
        this.subjectivePending = subjectivePending;
    }
}
