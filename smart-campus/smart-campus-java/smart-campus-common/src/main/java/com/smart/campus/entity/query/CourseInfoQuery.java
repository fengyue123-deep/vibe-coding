package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 课程信息表查询对象
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseInfoQuery extends BaseParam {
	/**
	 * 课程ID(UUID)
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 课程名称
	*/

	private String courseName;

	private String courseNameFuzzy;

	/**
	 * 课程类型：1必修 2选修
	*/

	private Integer courseType;

	/**
	 * 授课教师ID（sys_user.user_id，角色=教师）
	*/

	private Long teacherId;

	/**
	 * 课程封面图对应的资源ID(resource_info.resource_id)
	*/

	private String coverResourceId;

	private String coverResourceIdFuzzy;

	/**
	 * 课程简介
	*/

	private String description;

	private String descriptionFuzzy;

	/**
	 * 学分
	*/

	private BigDecimal credit;

	/**
	 * 总学时
	*/

	private Integer totalHours;

	/**
	 * 排序
	*/

	private Integer sortOrder;

	/**
	 * 状态：1启用 0停用
	*/

	private Integer status;

	/**
	 * 录制状态：0录制中 1录制完成
	*/

	private Integer recordStatus;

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


	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

	public String getCourseName() {
		return courseName;
	}

	public void setCourseType(Integer courseType) {
		this.courseType = courseType;
	}

	public Integer getCourseType() {
		return courseType;
	}

	public void setTeacherId(Long teacherId) {
		this.teacherId = teacherId;
	}

	public Long getTeacherId() {
		return teacherId;
	}

	public void setCoverResourceId(String coverResourceId) {
		this.coverResourceId = coverResourceId;
	}

	public String getCoverResourceId() {
		return coverResourceId;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	public void setCredit(BigDecimal credit) {
		this.credit = credit;
	}

	public BigDecimal getCredit() {
		return credit;
	}

	public void setTotalHours(Integer totalHours) {
		this.totalHours = totalHours;
	}

	public Integer getTotalHours() {
		return totalHours;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
	}

	public void setRecordStatus(Integer recordStatus) {
		this.recordStatus = recordStatus;
	}

	public Integer getRecordStatus() {
		return recordStatus;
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

	public void setCourseIdFuzzy(String courseIdFuzzy) {
		this.courseIdFuzzy = courseIdFuzzy;
	}

	public String getCourseIdFuzzy() {
		return courseIdFuzzy;
	}

	public void setCourseNameFuzzy(String courseNameFuzzy) {
		this.courseNameFuzzy = courseNameFuzzy;
	}

	public String getCourseNameFuzzy() {
		return courseNameFuzzy;
	}

	public void setCoverResourceIdFuzzy(String coverResourceIdFuzzy) {
		this.coverResourceIdFuzzy = coverResourceIdFuzzy;
	}

	public String getCoverResourceIdFuzzy() {
		return coverResourceIdFuzzy;
	}

	public void setDescriptionFuzzy(String descriptionFuzzy) {
		this.descriptionFuzzy = descriptionFuzzy;
	}

	public String getDescriptionFuzzy() {
		return descriptionFuzzy;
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