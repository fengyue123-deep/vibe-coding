package com.smart.campus.web.entity.vo;

/**
 * 学生端学习计划视图对象
 * 按课程 → 章节展示计划，日期 / 时段格式化为前端直接展示的字符串。
 */
public class StudyPlanWebVO {

    /**
     * 计划ID
     */
    private Long planId;

    /**
     * 课程ID
     */
    private String courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 章节ID；为空表示课程级计划
     */
    private String chapterId;

    /**
     * 章节名称
     */
    private String chapterName;

    /**
     * 计划学习日期（yyyy-MM-dd）
     */
    private String planDate;

    /**
     * 计划开始时间（HH:mm）
     */
    private String startTime;

    /**
     * 计划结束时间（HH:mm）
     */
    private String endTime;

    /**
     * 优先级：1高 2普通 3低
     */
    private Integer priority;

    /**
     * 计划备注
     */
    private String remark;

    /**
     * 完成状态：1已完成 0未完成
     */
    private Integer completed;

    /**
     * 完成时间（yyyy-MM-dd HH:mm:ss），未完成时为空
     */
    private String finishTime;

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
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

    public String getChapterId() {
        return chapterId;
    }

    public void setChapterId(String chapterId) {
        this.chapterId = chapterId;
    }

    public String getChapterName() {
        return chapterName;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public String getPlanDate() {
        return planDate;
    }

    public void setPlanDate(String planDate) {
        this.planDate = planDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getCompleted() {
        return completed;
    }

    public void setCompleted(Integer completed) {
        this.completed = completed;
    }

    public String getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(String finishTime) {
        this.finishTime = finishTime;
    }
}
