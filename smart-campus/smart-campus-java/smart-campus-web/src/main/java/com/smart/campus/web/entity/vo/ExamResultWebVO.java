package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 学生端考试成绩 / 答卷结果视图
 */
public class ExamResultWebVO {

    /**
     * 提交ID
     */
    private String submitId;

    /**
     * 考试ID
     */
    private String examId;

    /**
     * 考试名称
     */
    private String examName;

    /**
     * 提交状态：0作答中 1待批阅 2批阅完成
     */
    private Integer status;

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

    /**
     * 提交时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;

    /**
     * 答题明细
     */
    private List<ExamAnswerDetailWebVO> answers;

    public String getSubmitId() {
        return submitId;
    }

    public void setSubmitId(String submitId) {
        this.submitId = submitId;
    }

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    public List<ExamAnswerDetailWebVO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<ExamAnswerDetailWebVO> answers) {
        this.answers = answers;
    }
}
