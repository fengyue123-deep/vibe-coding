package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 系统公告表查询对象
 * @author: FengYue
 * @date: 2026/11/22
 */
public class SysNoticeQuery extends BaseParam {
	/**
	 * 公告ID(UUID)
	*/

	private String noticeId;

	private String noticeIdFuzzy;

	/**
	 * 公告标题
	*/

	private String noticeTitle;

	private String noticeTitleFuzzy;

	/**
	 * 公告正文（富文本）
	*/

	private String noticeContent;

	private String noticeContentFuzzy;

	/**
	 * 发布范围：1全部用户 2学生 3指定班级 4指定专业
	*/

	private Integer publishScope;

	/**
	 * 发布目标ID 班级ID,专业ID
	*/

	private String targetId;

	private String targetIdFuzzy;

	/**
	 * 发布人ID（sys_user.user_id）
	*/

	private Long publisherId;

	/**
	 * 发布时间，为空表示未发布
	*/

	private Date publishTime;

	private String publishTimeStart;

	private String publishTimeEnd;

	/**
	 * 状态：1已发布 0未发布
	*/

	private Integer status;

	/**
	 * 创建时间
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


	public void setNoticeId(String noticeId) {
		this.noticeId = noticeId;
	}

	public String getNoticeId() {
		return noticeId;
	}

	public void setNoticeTitle(String noticeTitle) {
		this.noticeTitle = noticeTitle;
	}

	public String getNoticeTitle() {
		return noticeTitle;
	}

	public void setNoticeContent(String noticeContent) {
		this.noticeContent = noticeContent;
	}

	public String getNoticeContent() {
		return noticeContent;
	}

	public void setPublishScope(Integer publishScope) {
		this.publishScope = publishScope;
	}

	public Integer getPublishScope() {
		return publishScope;
	}

	public void setTargetId(String targetId) {
		this.targetId = targetId;
	}

	public String getTargetId() {
		return targetId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublishTime(Date publishTime) {
		this.publishTime = publishTime;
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

	public void setNoticeIdFuzzy(String noticeIdFuzzy) {
		this.noticeIdFuzzy = noticeIdFuzzy;
	}

	public String getNoticeIdFuzzy() {
		return noticeIdFuzzy;
	}

	public void setNoticeTitleFuzzy(String noticeTitleFuzzy) {
		this.noticeTitleFuzzy = noticeTitleFuzzy;
	}

	public String getNoticeTitleFuzzy() {
		return noticeTitleFuzzy;
	}

	public void setNoticeContentFuzzy(String noticeContentFuzzy) {
		this.noticeContentFuzzy = noticeContentFuzzy;
	}

	public String getNoticeContentFuzzy() {
		return noticeContentFuzzy;
	}

	public void setTargetIdFuzzy(String targetIdFuzzy) {
		this.targetIdFuzzy = targetIdFuzzy;
	}

	public String getTargetIdFuzzy() {
		return targetIdFuzzy;
	}

	public void setPublishTimeStart(String publishTimeStart) {
		this.publishTimeStart = publishTimeStart;
	}

	public String getPublishTimeStart() {
		return publishTimeStart;
	}

	public void setPublishTimeEnd(String publishTimeEnd) {
		this.publishTimeEnd = publishTimeEnd;
	}

	public String getPublishTimeEnd() {
		return publishTimeEnd;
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