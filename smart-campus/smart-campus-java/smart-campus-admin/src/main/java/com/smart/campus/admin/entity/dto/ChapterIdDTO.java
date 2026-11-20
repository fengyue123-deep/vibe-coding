package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 仅携带章节ID的入参（加载课时列表）
 */
public class ChapterIdDTO {

    /**
     * 章节ID
     */
    @NotBlank(message = "章节ID不能为空")
    private String chapterId;

    public String getChapterId() {
        return chapterId;
    }

    public void setChapterId(String chapterId) {
        this.chapterId = chapterId;
    }
}
