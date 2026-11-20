package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 课程信息表
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseInfo implements Serializable{
	/**
	 * 课程ID(UUID)
	*/

	private String courseId;
	/**
	 * 课程名称
	*/

	private String courseName;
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
	/**
	 * 课程简介
	*/

	private String description;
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

	@JsonIgnore
	private Integer status;
	/**
	 * 录制状态：0录制中 1录制完成
	*/

	private Integer recordStatus;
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

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setCourseName(String course_name) {
		this.courseName = course_name;
	}

	public String getCourseName() {
		return courseName;
	}

	public void setCourseType(Integer course_type) {
		this.courseType = course_type;
	}

	public Integer getCourseType() {
		return courseType;
	}

	public void setTeacherId(Long teacher_id) {
		this.teacherId = teacher_id;
	}

	public Long getTeacherId() {
		return teacherId;
	}

	public void setCoverResourceId(String cover_resource_id) {
		this.coverResourceId = cover_resource_id;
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

	public void setTotalHours(Integer total_hours) {
		this.totalHours = total_hours;
	}

	public Integer getTotalHours() {
		return totalHours;
	}

	public void setSortOrder(Integer sort_order) {
		this.sortOrder = sort_order;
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

	public void setRecordStatus(Integer record_status) {
		this.recordStatus = record_status;
	}

	public Integer getRecordStatus() {
		return recordStatus;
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
		return "CourseInfo { "+"课程ID(UUID)="+(courseId == null ? "空" : courseId)+",课程名称="+(courseName == null ? "空" : courseName)+",课程类型：1必修 2选修="+(courseType == null ? "空" : courseType)+",授课教师ID（sys_user.user_id，角色=教师）="+(teacherId == null ? "空" : teacherId)+",课程封面图对应的资源ID(resource_info.resource_id)="+(coverResourceId == null ? "空" : coverResourceId)+",课程简介="+(description == null ? "空" : description)+",学分="+(credit == null ? "空" : credit)+",总学时="+(totalHours == null ? "空" : totalHours)+",排序="+(sortOrder == null ? "空" : sortOrder)+",状态：1启用 0停用="+(status == null ? "空" : status)+",录制状态：0录制中 1录制完成="+(recordStatus == null ? "空" : recordStatus)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}