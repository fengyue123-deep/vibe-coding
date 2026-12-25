package com.smart.campus.web.entity.vo;

/**
 * 学生端消息中心消息视图对象
 * 合并 message_receive（阅读状态）与 message_info（标题 / 内容 / 业务关联），
 * 批阅消息额外补充 examId / courseResourceId 供前端跳转详情页。
 */
public class MessageWebVO {

    /**
     * 接收记录主键
     */
    private Long id;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 消息类型：1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息
     */
    private Integer messageType;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容（纯文本）
     */
    private String content;

    /**
     * 关联业务ID（1=课程ID 2=考试ID 3/4=提交ID 5=公告ID）
     */
    private String bizId;

    /**
     * 关联课程ID
     */
    private String courseId;

    /**
     * 关联考试ID（仅考试批阅消息有值）
     */
    private String examId;

    /**
     * 关联课时资源ID（仅课后习题批阅消息有值）
     */
    private String courseResourceId;

    /**
     * 发送人ID
     */
    private Long senderId;

    /**
     * 发送人姓名
     */
    private String senderName;

    /**
     * 阅读状态：0未读 1已读
     */
    private Integer readStatus;

    /**
     * 阅读时间（yyyy-MM-dd HH:mm:ss）
     */
    private String readTime;

    /**
     * 接收时间（yyyy-MM-dd HH:mm:ss）
     */
    private String createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public Integer getMessageType() {
        return messageType;
    }

    public void setMessageType(Integer messageType) {
        this.messageType = messageType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getBizId() {
        return bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getCourseResourceId() {
        return courseResourceId;
    }

    public void setCourseResourceId(String courseResourceId) {
        this.courseResourceId = courseResourceId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public Integer getReadStatus() {
        return readStatus;
    }

    public void setReadStatus(Integer readStatus) {
        this.readStatus = readStatus;
    }

    public String getReadTime() {
        return readTime;
    }

    public void setReadTime(String readTime) {
        this.readTime = readTime;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
