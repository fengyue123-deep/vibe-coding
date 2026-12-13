package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 提交ID入参（查看答卷详情）
 */
public class SubmitIdDTO {

    @NotBlank(message = "提交ID不能为空")
    private String submitId;

    public String getSubmitId() {
        return submitId;
    }

    public void setSubmitId(String submitId) {
        this.submitId = submitId;
    }
}
