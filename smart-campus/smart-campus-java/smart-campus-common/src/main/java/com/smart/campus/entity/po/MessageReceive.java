package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 消息接收表
 * @author: FengYue
 * @date: 2026/12/25
 */
public class MessageReceive implements Serializable{
	/**
	 * 主键
	*/

	private Long id;
	/**
	 * 消息ID（message_info.message_id）
	*/

	private String messageId;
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

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date readTime;
	/**
	 * 接收时间（列表排序字段）
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;
	/**
	 * 更新时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date updateTime;

	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setMessageId(String message_id) {
		this.messageId = message_id;
	}

	public String getMessageId() {
		return messageId;
	}

	public void setReceiverId(Long receiver_id) {
		this.receiverId = receiver_id;
	}

	public Long getReceiverId() {
		return receiverId;
	}

	public void setMessageType(Integer message_type) {
		this.messageType = message_type;
	}

	public Integer getMessageType() {
		return messageType;
	}

	public void setReadStatus(Integer read_status) {
		this.readStatus = read_status;
	}

	public Integer getReadStatus() {
		return readStatus;
	}

	public void setReadTime(Date read_time) {
		this.readTime = read_time;
	}

	public Date getReadTime() {
		return readTime;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setUpdateTime(Date update_time) {
		this.updateTime = update_time;
	}

	public Date getUpdateTime() {
		return updateTime;
	}
	@Override
	public String toString() {
		return "MessageReceive { "+"主键="+(id == null ? "空" : id)+",消息ID（message_info.message_id）="+(messageId == null ? "空" : messageId)+",接收人ID（sys_user.user_id，学生）="+(receiverId == null ? "空" : receiverId)+",消息类型冗余（1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息），列表按类型筛选免回表="+(messageType == null ? "空" : messageType)+",阅读状态：0未读 1已读="+(readStatus == null ? "空" : readStatus)+",阅读时间="+(readTime == null ? "空" : DateUtils.format(readTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",接收时间（列表排序字段）="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}