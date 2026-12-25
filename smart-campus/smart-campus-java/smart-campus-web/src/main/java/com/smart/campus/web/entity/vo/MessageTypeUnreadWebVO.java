package com.smart.campus.web.entity.vo;

/**
 * 单类型未读数
 */
public class MessageTypeUnreadWebVO {

    /**
     * 消息类型：1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息
     */
    private Integer messageType;

    /**
     * 未读数量
     */
    private Integer count;

    public Integer getMessageType() {
        return messageType;
    }

    public void setMessageType(Integer messageType) {
        this.messageType = messageType;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
