package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 教师信息表
 * @author: FengYue
 * @date: 2026/08/22
 */
public class Teacher implements Serializable{
	/**
	 * 关联用户ID（sys_user.user_id，role_type=2）
	*/

	private Long userId;
	/**
	 * 工号
	*/

	private String teacherNo;
	/**
	 * 所属院系ID
	*/

	private Long departmentId;
	/**
	 * 职称，如教授/副教授
	*/

	private String title;
	/**
	 * 入职日期
	*/

	@JsonFormat (pattern = "yyyy-MM-dd",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private Date entryDate;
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

	public void setUserId(Long user_id) {
		this.userId = user_id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setTeacherNo(String teacher_no) {
		this.teacherNo = teacher_no;
	}

	public String getTeacherNo() {
		return teacherNo;
	}

	public void setDepartmentId(Long department_id) {
		this.departmentId = department_id;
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

	public void setEntryDate(Date entry_date) {
		this.entryDate = entry_date;
	}

	public Date getEntryDate() {
		return entryDate;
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
		return "Teacher { "+"关联用户ID（sys_user.user_id，role_type=2）="+(userId == null ? "空" : userId)+",工号="+(teacherNo == null ? "空" : teacherNo)+",所属院系ID="+(departmentId == null ? "空" : departmentId)+",职称，如教授/副教授="+(title == null ? "空" : title)+",入职日期="+(entryDate == null ? "空" : DateUtils.format(entryDate, DateTimePatternEnum.YYYY_MM_DD.getPattern()))+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}