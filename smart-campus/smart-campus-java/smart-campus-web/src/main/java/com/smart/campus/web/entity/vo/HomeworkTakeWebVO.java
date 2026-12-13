package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生端课后习题作答页视图
 * 展示习题基础信息与题目（不含答案）；若已提交，携带当前提交状态用于引导查看结果。
 */
public class HomeworkTakeWebVO {

    /**
     * 课后习题资源ID（course_resource.id）
     */
    private String courseResourceId;

    /**
     * 试卷ID
     */
    private String paperId;

    /**
     * 习题名称（取自试卷名称）
     */
    private String homeworkName;

    /**
     * 习题说明
     */
    private String description;

    /**
     * 课程ID
     */
    private String courseId;

    /**
     * 课时ID
     */
    private String lessonId;

    /**
     * 时长（分钟，0表示不限时）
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getLessonId() {
        return lessonId;
    }

    public void setLessonId(String lessonId) {
        this.lessonId = lessonId;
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
