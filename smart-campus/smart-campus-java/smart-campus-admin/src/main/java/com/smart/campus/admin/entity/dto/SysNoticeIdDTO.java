package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 公告ID入参（详情 / 删除共用）
 */
public class SysNoticeIdDTO {

    /**
     * 公告ID
     */
    @NotBlank(message = "公告ID不能为空")
    private String noticeId;

    public String getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(String noticeId) {
        this.noticeId = noticeId;
    }
}
