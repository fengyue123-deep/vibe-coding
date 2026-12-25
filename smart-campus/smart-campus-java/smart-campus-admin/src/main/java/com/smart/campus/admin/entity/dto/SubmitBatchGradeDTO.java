package com.smart.campus.admin.entity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 答卷批量批阅入参（改完多道简答题后一键提交，考试 / 课后习题共用）
 */
public class SubmitBatchGradeDTO {

    /**
     * 提交ID
     */
    @NotBlank(message = "提交ID不能为空")
    private String submitId;

    /**
     * 批阅明细列表
     */
    @Valid
    @NotEmpty(message = "批阅明细不能为空")
    private List<SubmitGradeDTO> answers;

    public String getSubmitId() {
        return submitId;
    }

    public void setSubmitId(String submitId) {
        this.submitId = submitId;
    }

    public List<SubmitGradeDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<SubmitGradeDTO> answers) {
        this.answers = answers;
    }
}
