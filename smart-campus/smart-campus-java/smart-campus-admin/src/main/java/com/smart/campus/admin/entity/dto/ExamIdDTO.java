package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 考试ID入参（详情 / 删除共用）
 */
public class ExamIdDTO {

    /**
     * 考试ID
     */
    @NotBlank(message = "考试ID不能为空")
    private String examId;

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }
}
