package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 仅携带课程ID的入参（详情 / 删除 / 加载章节列表共用）
 */
public class CourseIdDTO {

    /**
     * 课程ID
     */
    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}
