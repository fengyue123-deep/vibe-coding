package com.smart.campus.web.entity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增学习计划入参
 * 学生按课程（可具体到章节）规划某天的学习时段与优先级。
 */
public class StudyPlanAddWebDTO {

    /**
     * 课程ID（必填，需在当前学生班级选课范围内）
     */
    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    /**
     * 章节ID；为空表示课程级计划
     */
    private String chapterId;

    /**
     * 计划学习日期（yyyy-MM-dd）
     */
    @NotBlank(message = "计划日期不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "计划日期格式不正确")
    private String planDate;

    /**
     * 计划开始时间（HH:mm）
     */
    @NotBlank(message = "开始时间不能为空")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "开始时间格式不正确")
    private String startTime;

    /**
     * 计划结束时间（HH:mm）
     */
    @NotBlank(message = "结束时间不能为空")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "结束时间格式不正确")
    private String endTime;

    /**
     * 优先级：1高 2普通 3低，默认普通
     */
    @Min(value = 1, message = "优先级不合法")
    @Max(value = 3, message = "优先级不合法")
    private Integer priority;

    /**
     * 计划备注
     */
    @Size(max = 500, message = "计划备注不能超过500个字符")
    private String remark;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getChapterId() {
        return chapterId;
    }

    public void setChapterId(String chapterId) {
        this.chapterId = chapterId;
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
}
