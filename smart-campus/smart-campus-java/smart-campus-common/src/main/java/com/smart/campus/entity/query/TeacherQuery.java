package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 教师信息表查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class TeacherQuery extends BaseParam {
	/**
	 * 关联用户ID（sys_user.user_id，role_type=2）
	*/

	private Long userId;

	/**
	 * 工号
	*/

	private String teacherNo;

	private String teacherNoFuzzy;

	/**
	 * 所属院系ID
	*/

	private Long departmentId;

	/**
	 * 职称，如教授/副教授
	*/

	private String title;

	private String titleFuzzy;

	/**
	 * 入职日期
	*/

	private Date entryDate;

	private String entryDateStart;

	private String entryDateEnd;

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


	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setTeacherNo(String teacherNo) {
		this.teacherNo = teacherNo;
	}

	public String getTeacherNo() {
		return teacherNo;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}

	public void setEntryDate(Date entryDate) {
		this.entryDate = entryDate;
	}

	public Date getEntryDate() {
		return entryDate;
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

	public void setTeacherNoFuzzy(String teacherNoFuzzy) {
		this.teacherNoFuzzy = teacherNoFuzzy;
	}

	public String getTeacherNoFuzzy() {
		return teacherNoFuzzy;
	}

	public void setTitleFuzzy(String titleFuzzy) {
		this.titleFuzzy = titleFuzzy;
	}

	public String getTitleFuzzy() {
		return titleFuzzy;
	}

	public void setEntryDateStart(String entryDateStart) {
		this.entryDateStart = entryDateStart;
	}

	public String getEntryDateStart() {
		return entryDateStart;
	}

	public void setEntryDateEnd(String entryDateEnd) {
		this.entryDateEnd = entryDateEnd;
	}

	public String getEntryDateEnd() {
		return entryDateEnd;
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