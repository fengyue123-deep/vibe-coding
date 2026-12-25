package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生端学习分析 - 考试成绩视图对象
 * 仅统计已批阅完成的考试提交。
 */
public class StudyAnalysisExamWebVO {

    /**
     * 考试ID
     */
    private String examId;

    /**
     * 考试名称
     */
    private String examName;

    /**
     * 所属课程ID
     */
    private String courseId;

    /**
     * 所属课程名称
     */
    private String courseName;

    /**
     * 最终得分
     */
    private BigDecimal score;

    /**
     * 试卷总分
     */
    private BigDecimal totalScore;

    /**
     * 及格分（0 表示不设）
     */
    private BigDecimal passScore;

    /**
     * 是否及格：1及格 0不及格
     */
    private Integer isPass;

    /**
     * 提交时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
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

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }
}
