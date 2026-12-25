package com.smart.campus.web.entity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 更新学习计划完成状态入参
 */
public class StudyPlanUpdateCompletedWebDTO {

    /**
     * 计划ID（必填）
     */
    @NotNull(message = "计划ID不能为空")
    private Long planId;

    /**
     * 完成状态：1已完成 0未完成
     */
    @NotNull(message = "完成状态不能为空")
    @Min(value = 0, message = "完成状态不合法")
    @Max(value = 1, message = "完成状态不合法")
    private Integer completed;

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public Integer getCompleted() {
        return completed;
    }

    public void setCompleted(Integer completed) {
        this.completed = completed;
    }
}
