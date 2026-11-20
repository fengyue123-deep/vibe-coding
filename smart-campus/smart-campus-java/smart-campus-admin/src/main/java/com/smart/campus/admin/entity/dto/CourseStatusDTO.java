package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 课程状态修改入参：列表内直接启用 / 停用
 */
public class CourseStatusDTO {

    /**
     * 课程ID
     */
    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    /**
     * 状态：1启用 / 0停用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
