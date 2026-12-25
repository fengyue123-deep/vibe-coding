package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 消息内容表
 * @author: FengYue
 * @date: 2026/12/25
 */
public class MessageInfo implements Serializable{
	/**
	 * 消息ID（UUID）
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
	 * 消息内容（业务消息为纯文本摘要，公告消息为富文本快照）
	*/

	private String content;
	/**
	 * 关联业务ID，含义随 message_type：1=课程ID(course_info.course_id) 2=考试ID(exam_info.exam_id) 3/4=提交ID(paper_submit.submit_id) 5=公告ID(sys_notice.notice_id)
	*/

	private String bizId;
	/**
	 * 关联课程ID（course_info.course_id，用于消息详情跳转；公告消息/跨课程统考可为空）
	*/

	private String courseId;
	/**
	 * 发送人ID（sys_user.user_id：课程通知/考试为授课教师，批阅消息为批阅教师，公告为发布人）
	*/

	private Long senderId;
	/**
	 * 消息产生时间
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

	public void setMessageId(String message_id) {
		this.messageId = message_id;
	}

	public String getMessageId() {
		return messageId;
	}

	public void setMessageType(Integer message_type) {
		this.messageType = message_type;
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

	public void setBizId(String biz_id) {
		this.bizId = biz_id;
	}

	public String getBizId() {
		return bizId;
	}

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setSenderId(Long sender_id) {
		this.senderId = sender_id;
	}

	public Long getSenderId() {
		return senderId;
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
		return "MessageInfo { "+"消息ID（UUID）="+(messageId == null ? "空" : messageId)+",消息类型：1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息="+(messageType == null ? "空" : messageType)+",消息标题="+(title == null ? "空" : title)+",消息内容（业务消息为纯文本摘要，公告消息为富文本快照）="+(content == null ? "空" : content)+",关联业务ID，含义随 message_type：1=课程ID(course_info.course_id) 2=考试ID(exam_info.exam_id) 3/4=提交ID(paper_submit.submit_id) 5=公告ID(sys_notice.notice_id)="+(bizId == null ? "空" : bizId)+",关联课程ID（course_info.course_id，用于消息详情跳转；公告消息/跨课程统考可为空）="+(courseId == null ? "空" : courseId)+",发送人ID（sys_user.user_id：课程通知/考试为授课教师，批阅消息为批阅教师，公告为发布人）="+(senderId == null ? "空" : senderId)+",消息产生时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}