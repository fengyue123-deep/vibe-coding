package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 消息接收表查询对象
 * @author: FengYue
 * @date: 2026/12/25
 */
public class MessageReceiveQuery extends BaseParam {
	/**
	 * 主键
	*/

	private Long id;

	/**
	 * 消息ID（message_info.message_id）
	*/

	private String messageId;

	private String messageIdFuzzy;

	/**
	 * 接收人ID（sys_user.user_id，学生）
	*/

	private Long receiverId;

	/**
	 * 消息类型冗余（1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息），列表按类型筛选免回表
	*/

	private Integer messageType;

	/**
	 * 阅读状态：0未读 1已读
	*/

	private Integer readStatus;

	/**
	 * 阅读时间
	*/

	private Date readTime;

	private String readTimeStart;

	private String readTimeEnd;

	/**
	 * 接收时间（列表排序字段）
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


	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setMessageId(String messageId) {
		this.messageId = messageId;
	}

	public String getMessageId() {
		return messageId;
	}

	public void setReceiverId(Long receiverId) {
		this.receiverId = receiverId;
	}

	public Long getReceiverId() {
		return receiverId;
	}

	public void setMessageType(Integer messageType) {
		this.messageType = messageType;
	}

	public Integer getMessageType() {
		return messageType;
	}

	public void setReadStatus(Integer readStatus) {
		this.readStatus = readStatus;
	}

	public Integer getReadStatus() {
		return readStatus;
	}

	public void setReadTime(Date readTime) {
		this.readTime = readTime;
	}

	public Date getReadTime() {
		return readTime;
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

	public void setReadTimeStart(String readTimeStart) {
		this.readTimeStart = readTimeStart;
	}

	public String getReadTimeStart() {
		return readTimeStart;
	}

	public void setReadTimeEnd(String readTimeEnd) {
		this.readTimeEnd = readTimeEnd;
	}

	public String getReadTimeEnd() {
		return readTimeEnd;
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