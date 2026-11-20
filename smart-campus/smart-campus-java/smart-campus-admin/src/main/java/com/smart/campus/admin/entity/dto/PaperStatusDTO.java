package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 试卷状态修改入参：列表内直接启用 / 禁用
 */
public class PaperStatusDTO {

    /**
     * 试卷ID
     */
    @NotBlank(message = "试卷ID不能为空")
    private String paperId;

    /**
     * 状态：1启用 / 0禁用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    public String getPaperId() {
        return paperId;
    }

    public void setPaperId(String paperId) {
        this.paperId = paperId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
