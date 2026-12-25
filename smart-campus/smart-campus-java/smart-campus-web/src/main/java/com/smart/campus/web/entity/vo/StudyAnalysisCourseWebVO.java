package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生端学习分析 - 课程学习进度视图对象
 * 进度取自学时 / 课程学习进度表，含首次学习时间与最近学习时间。
 */
public class StudyAnalysisCourseWebVO {

    /**
     * 课程ID(UUID)
     */
    private String courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 学习进度（0-100，已学完课时数 / 总课时数）
     */
    private Integer progress;

    /**
     * 累计学习时长（秒）
     */
    private Integer learnSeconds;

    /**
     * 累计学习时长（小时，保留 1 位小数）
     */
    private BigDecimal learnHours;

    /**
     * 最近学习课时ID
     */
    private String lastLessonId;

    /**
     * 首次学习时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 最近学习时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastStudyTime;

    /**
     * 学完时间（进度达到 100 时写入）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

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

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public Integer getLearnSeconds() {
        return learnSeconds;
    }

    public void setLearnSeconds(Integer learnSeconds) {
        this.learnSeconds = learnSeconds;
    }

    public BigDecimal getLearnHours() {
        return learnHours;
    }

    public void setLearnHours(BigDecimal learnHours) {
        this.learnHours = learnHours;
    }

    public String getLastLessonId() {
        return lastLessonId;
    }

    public void setLastLessonId(String lastLessonId) {
        this.lastLessonId = lastLessonId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getLastStudyTime() {
        return lastStudyTime;
    }

    public void setLastStudyTime(Date lastStudyTime) {
        this.lastStudyTime = lastStudyTime;
    }

    public Date getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(Date finishTime) {
        this.finishTime = finishTime;
    }
}
