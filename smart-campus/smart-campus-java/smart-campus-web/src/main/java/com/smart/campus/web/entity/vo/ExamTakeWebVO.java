package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 学生端考试作答页视图
 * 展示考试基础信息与题目（不含答案）；若已提交，携带当前提交状态用于引导查看结果。
 */
public class ExamTakeWebVO {

    /**
     * 考试ID
     */
    private String examId;

    /**
     * 考试名称
     */
    private String examName;

    /**
     * 试卷名称
     */
    private String paperName;

    /**
     * 考试说明
     */
    private String description;

    /**
     * 开考时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 考试时长（分钟，0表示不限时）
     */
    private Integer duration;

    /**
     * 试卷总分
     */
    private BigDecimal totalScore;

    /**
     * 及格分（0表示不设）
     */
    private BigDecimal passScore;

    /**
     * 当前考试状态：pending / ongoing / finished
     */
    private String status;

    /**
     * 是否已提交（存在已提交的答卷）
     */
    private Boolean submitted;

    /**
     * 提交状态：0作答中 1待批阅 2批阅完成（未提交为 null）
     */
    private Integer submitStatus;

    /**
     * 题目列表
     */
    private List<ExamQuestionWebVO> questions;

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

    public String getPaperName() {
        return paperName;
    }

    public void setPaperName(String paperName) {
        this.paperName = paperName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getSubmitted() {
        return submitted;
    }

    public void setSubmitted(Boolean submitted) {
        this.submitted = submitted;
    }

    public Integer getSubmitStatus() {
        return submitStatus;
    }

    public void setSubmitStatus(Integer submitStatus) {
        this.submitStatus = submitStatus;
    }

    public List<ExamQuestionWebVO> getQuestions() {
        return questions;
    }

    public void setQuestions(List<ExamQuestionWebVO> questions) {
        this.questions = questions;
    }
}
