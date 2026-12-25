package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 消息内容表查询对象
 * @author: FengYue
 * @date: 2026/12/25
 */
public class MessageInfoQuery extends BaseParam {
	/**
	 * 消息ID（UUID）
	*/

	private String messageId;

	private String messageIdFuzzy;

	/**
	 * 消息ID集合（批量查询用）
	*/
	private java.util.List<String> messageIds;

	/**
	 * 消息类型：1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息
	*/

	private Integer messageType;

	/**
	 * 消息标题
	*/

	private String title;

	private String titleFuzzy;

	/**
	 * 消息内容（业务消息为纯文本摘要，公告消息为富文本快照）
	*/

	private String content;

	private String contentFuzzy;

	/**
	 * 关联业务ID，含义随 message_type：1=课程ID(course_info.course_id) 2=考试ID(exam_info.exam_id) 3/4=提交ID(paper_submit.submit_id) 5=公告ID(sys_notice.notice_id)
	*/

	private String bizId;

	private String bizIdFuzzy;

	/**
	 * 关联课程ID（course_info.course_id，用于消息详情跳转；公告消息/跨课程统考可为空）
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 发送人ID（sys_user.user_id：课程通知/考试为授课教师，批阅消息为批阅教师，公告为发布人）
	*/

	private Long senderId;

	/**
	 * 消息产生时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;

	/**
	 * 更新时间
	*/

	private Date updateTime;

	private String updateTimeStart;

	private String updateTimeEnd;


	public void setMessageId(String messageId) {
		this.messageId = messageId;
	}

	public String getMessageId() {
		return messageId;
	}

	public void setMessageType(Integer messageType) {
		this.messageType = messageType;
	}

	public Integer getMessageType() {
		return messageType;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getContent() {
		return content;
	}

	public void setBizId(String bizId) {
		this.bizId = bizId;
	}

	public String getBizId() {
		return bizId;
	}

	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setSenderId(Long senderId) {
		this.senderId = senderId;
	}

	public Long getSenderId() {
		return senderId;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setMessageIdFuzzy(String messageIdFuzzy) {
		this.messageIdFuzzy = messageIdFuzzy;
	}

	public String getMessageIdFuzzy() {
		return messageIdFuzzy;
	}

	public void setMessageIds(java.util.List<String> messageIds) {
		this.messageIds = messageIds;
	}

	public java.util.List<String> getMessageIds() {
		return messageIds;
	}

	public void setTitleFuzzy(String titleFuzzy) {
		this.titleFuzzy = titleFuzzy;
	}

	public String getTitleFuzzy() {
		return titleFuzzy;
	}

	public void setContentFuzzy(String contentFuzzy) {
		this.contentFuzzy = contentFuzzy;
	}

	public String getContentFuzzy() {
		return contentFuzzy;
	}

	public void setBizIdFuzzy(String bizIdFuzzy) {
		this.bizIdFuzzy = bizIdFuzzy;
	}

	public String getBizIdFuzzy() {
		return bizIdFuzzy;
	}

	public void setCourseIdFuzzy(String courseIdFuzzy) {
		this.courseIdFuzzy = courseIdFuzzy;
	}

	public String getCourseIdFuzzy() {
		return courseIdFuzzy;
	}

	public void setCreateTimeStart(String createTimeStart) {
		this.createTimeStart = createTimeStart;
	}

	public String getCreateTimeStart() {
		return createTimeStart;
	}

	public void setCreateTimeEnd(String createTimeEnd) {
		this.createTimeEnd = createTimeEnd;
	}

	public String getCreateTimeEnd() {
		return createTimeEnd;
	}

	public void setUpdateTimeStart(String updateTimeStart) {
		this.updateTimeStart = updateTimeStart;
	}

	public String getUpdateTimeStart() {
		return updateTimeStart;
	}

	public void setUpdateTimeEnd(String updateTimeEnd) {
		this.updateTimeEnd = updateTimeEnd;
	}

	public String getUpdateTimeEnd() {
		return updateTimeEnd;
	}

}