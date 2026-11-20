package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程写操作入参（新增 / 修改共用）
 * courseId 仅修改时必填。
 */
public class CourseSaveDTO {

    /**
     * 课程ID（修改时必填）
     */
    private String courseId;

    /**
     * 课程名称
     */
    @NotBlank(message = "课程名称不能为空")
    private String courseName;

    /**
     * 课程类型：1必修 2选修
     */
    @NotNull(message = "课程类型不能为空")
    private Integer courseType;

    /**
     * 授课教师ID（sys_user.user_id，角色=教师）
     */
    private Long teacherId;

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
     * 录制状态：0录制中 1录制完成
     */
    private Integer recordStatus;

    /**
     * 状态：1启用 0停用
     */
    private Integer status;

    /**
     * 课程所属班级ID集合
     */
    private List<Long> classIds;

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

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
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

    public Integer getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<Long> getClassIds() {
        return classIds;
    }

    public void setClassIds(List<Long> classIds) {
        this.classIds = classIds;
    }
}
