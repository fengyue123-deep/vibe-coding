package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 试卷题目写操作入参（组卷明细，分值可按卷调整）
 */
public class PaperQuestionSaveDTO {

    /**
     * 题目ID
     */
    @NotBlank(message = "题目ID不能为空")
    private String questionId;

    /**
     * 本卷该题分值
     */
    @NotNull(message = "题目分值不能为空")
    private BigDecimal score;

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }
}
