package com.smart.campus.web.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 标记单条消息已读入参
 */
public class MessageReadWebDTO {

    /**
     * 消息ID（必填）
     */
    @NotBlank(message = "消息ID不能为空")
    private String messageId;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
}
