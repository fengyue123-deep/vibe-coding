package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生端在线考试列表视图对象
 * 仅暴露学习场景需要的考试字段，状态按开考 / 截止时间实时计算：
 * pending 待参加、ongoing 进行中、finished 已结束。
 * 试卷名称 / 题目数 / 满分由 Biz 关联试卷批量补全。
 */
public class ExamInfoWebVO {

    /**
     * 考试ID
     */
    private String examId;

    /**
     * 考试名称
     */
    private String examName;

    /**
     * 所属课程ID（为空表示跨课程统考）
     */
    private String courseId;

    /**
     * 所属课程名称
     */
    private String courseName;

    /**
     * 授课教师姓名（跨课程统考时取创建人姓名）
     */
    private String teacherName;

    /**
     * 考试试卷ID
     */
    private String paperId;

    /**
     * 考试试卷名称
     */
    private String paperName;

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
     * 题目数量
     */
    private Integer questionCount;

    /**
     * 试卷总分（满分）
     */
    private BigDecimal totalScore;

    /**
     * 及格分（0表示不设）
     */
    private BigDecimal passScore;

    /**
     * 考试说明
     */
    private String description;

    /**
     * 考试状态：pending 待参加 / ongoing 进行中 / finished 已结束
     */
    private String status;

    /**
     * 当前学生提交状态：null 未提交 / 1 已提交待批阅 / 2 批阅完成
     */
    private Integer submitStatus;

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

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getPaperId() {
        return paperId;
    }

    public void setPaperId(String paperId) {
        this.paperId = paperId;
    }

    public String getPaperName() {
        return paperName;
    }

    public void setPaperName(String paperName) {
        this.paperName = paperName;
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

    public BigDecimal getPassScore() {
        return passScore;
    }

    public void setPassScore(BigDecimal passScore) {
        this.passScore = passScore;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getSubmitStatus() {
        return submitStatus;
    }

    public void setSubmitStatus(Integer submitStatus) {
        this.submitStatus = submitStatus;
    }
}
