package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 考试状态修改入参：列表内直接启用 / 停用
 */
public class ExamStatusDTO {

    /**
     * 考试ID
     */
    @NotBlank(message = "考试ID不能为空")
    private String examId;

    /**
     * 状态：1启用 / 0停用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
