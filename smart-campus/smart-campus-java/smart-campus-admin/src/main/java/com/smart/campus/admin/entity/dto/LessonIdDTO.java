package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 仅携带课时ID的入参（加载课时资源列表）
 */
public class LessonIdDTO {

    /**
     * 课时ID
     */
    @NotBlank(message = "课时ID不能为空")
    private String lessonId;

    public String getLessonId() {
        return lessonId;
    }

    public void setLessonId(String lessonId) {
        this.lessonId = lessonId;
    }
}
