package com.smart.campus.admin.entity.vo;

import java.math.BigDecimal;

/**
 * 课时下挂的课后习题视图（管理端批改树）
 */
public class HomeworkItemVO {

    /**
     * 课后习题资源ID（course_resource.id）
     */
    private String courseResourceId;

    /**
     * 试卷ID（paper_info.paper_id）
     */
    private String paperId;

    /**
     * 习题名称（取自试卷名称）
     */
    private String homeworkName;

    /**
     * 题目数量
     */
    private Integer questionCount;

    /**
     * 试卷总分
     */
    private BigDecimal totalScore;

    public String getCourseResourceId() {
        return courseResourceId;
    }

    public void setCourseResourceId(String courseResourceId) {
        this.courseResourceId = courseResourceId;
    }

    public String getPaperId() {
        return paperId;
    }

    public void setPaperId(String paperId) {
        this.paperId = paperId;
    }

    public String getHomeworkName() {
        return homeworkName;
    }

    public void setHomeworkName(String homeworkName) {
        this.homeworkName = homeworkName;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }
}
