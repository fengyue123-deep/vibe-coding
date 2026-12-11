package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生端课程详情视图对象
 * 课程基本信息 + 章节 → 课时 → 资源 三级结构，学习进度取自学时学习进度。
 */
public class CourseDetailWebVO {

    /**
     * 课程ID(UUID)
     */
    private String courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 课程类型：1必修 2选修
     */
    private Integer courseType;

    /**
     * 授课教师姓名
     */
    private String teacherName;

    /**
     * 课程封面图对应的资源ID(resource_info.resource_id)
     */
    private String coverResourceId;

    /**
     * 课程简介
     */
    private String description;

    /**
     * 学分
     */
    private BigDecimal credit;

    /**
     * 总学时
     */
    private Integer totalHours;

    /**
     * 章节数量
     */
    private Integer chapterCount;

    /**
     * 课时数量
     */
    private Integer lessonCount;

    /**
     * 学习进度（0-100，已学完课时数 / 总课时数）
     */
    private Integer progress;

    /**
     * 已学时长（小时）
     */
    private BigDecimal learnHours;

    /**
     * 章节列表（含课时与资源）
     */
    private List<CourseChapterWebVO> chapters;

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

    public Integer getCourseType() {
        return courseType;
    }

    public void setCourseType(Integer courseType) {
        this.courseType = courseType;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getCoverResourceId() {
        return coverResourceId;
    }

    public void setCoverResourceId(String coverResourceId) {
        this.coverResourceId = coverResourceId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getCredit() {
        return credit;
    }

    public void setCredit(BigDecimal credit) {
        this.credit = credit;
    }

    public Integer getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(Integer totalHours) {
        this.totalHours = totalHours;
    }

    public Integer getChapterCount() {
        return chapterCount;
    }

    public void setChapterCount(Integer chapterCount) {
        this.chapterCount = chapterCount;
    }

    public Integer getLessonCount() {
        return lessonCount;
    }

    public void setLessonCount(Integer lessonCount) {
        this.lessonCount = lessonCount;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public BigDecimal getLearnHours() {
        return learnHours;
    }

    public void setLearnHours(BigDecimal learnHours) {
        this.learnHours = learnHours;
    }

    public List<CourseChapterWebVO> getChapters() {
        return chapters;
    }

    public void setChapters(List<CourseChapterWebVO> chapters) {
        this.chapters = chapters;
    }
}
