package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 系统公告表
 * @author: FengYue
 * @date: 2026/11/22
 */
public class SysNotice implements Serializable{
	/**
	 * 公告ID(UUID)
	*/

	private String noticeId;
	/**
	 * 公告标题
	*/

	private String noticeTitle;
	/**
	 * 公告正文（富文本）
	*/

	private String noticeContent;
	/**
	 * 发布范围：1全部用户 2学生 3指定班级 4指定专业
	*/

	private Integer publishScope;
	/**
	 * 发布目标ID 班级ID,专业ID
	*/

	private String targetId;
	/**
	 * 发布人ID（sys_user.user_id）
	*/

	private Long publisherId;
	/**
	 * 发布时间，为空表示未发布
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date publishTime;
	/**
	 * 状态：1已发布 0未发布
	*/

	@JsonIgnore
	private Integer status;
	/**
	 * 创建时间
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

	public void setNoticeId(String notice_id) {
		this.noticeId = notice_id;
	}

	public String getNoticeId() {
		return noticeId;
	}

	public void setNoticeTitle(String notice_title) {
		this.noticeTitle = notice_title;
	}

	public String getNoticeTitle() {
		return noticeTitle;
	}

	public void setNoticeContent(String notice_content) {
		this.noticeContent = notice_content;
	}

	public String getNoticeContent() {
		return noticeContent;
	}

	public void setPublishScope(Integer publish_scope) {
		this.publishScope = publish_scope;
	}

	public Integer getPublishScope() {
		return publishScope;
	}

	public void setTargetId(String target_id) {
		this.targetId = target_id;
	}

	public String getTargetId() {
		return targetId;
	}

	public void setPublisherId(Long publisher_id) {
		this.publisherId = publisher_id;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublishTime(Date publish_time) {
		this.publishTime = publish_time;
	}

	public Date getPublishTime() {
		return publishTime;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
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
		return "SysNotice { "+"公告ID(UUID)="+(noticeId == null ? "空" : noticeId)+",公告标题="+(noticeTitle == null ? "空" : noticeTitle)+",公告正文（富文本）="+(noticeContent == null ? "空" : noticeContent)+",发布范围：1全部用户 2学生 3指定班级 4指定专业="+(publishScope == null ? "空" : publishScope)+",发布目标ID 班级ID,专业ID="+(targetId == null ? "空" : targetId)+",发布人ID（sys_user.user_id）="+(publisherId == null ? "空" : publisherId)+",发布时间，为空表示未发布="+(publishTime == null ? "空" : DateUtils.format(publishTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",状态：1已发布 0未发布="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}