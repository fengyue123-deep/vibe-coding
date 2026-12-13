package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 简答题人工批阅入参
 */
public class SubmitGradeDTO {

    /**
     * 答题明细ID
     */
    @NotNull(message = "答题明细ID不能为空")
    private String answerId;

    /**
     * 本题得分
     */
    @NotNull(message = "本题得分不能为空")
    private BigDecimal scoreObtained;

    /**
     * 批阅评语
     */
    private String teacherComment;

    public String getAnswerId() {
        return answerId;
    }

    public void setAnswerId(String answerId) {
        this.answerId = answerId;
    }

    public BigDecimal getScoreObtained() {
        return scoreObtained;
    }

    public void setScoreObtained(BigDecimal scoreObtained) {
        this.scoreObtained = scoreObtained;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }
}
