package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 公告状态修改入参：列表内直接发布 / 撤回
 */
public class SysNoticeStatusDTO {

    /**
     * 公告ID
     */
    @NotBlank(message = "公告ID不能为空")
    private String noticeId;

    /**
     * 状态：1已发布 0未发布
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    public String getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(String noticeId) {
        this.noticeId = noticeId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
