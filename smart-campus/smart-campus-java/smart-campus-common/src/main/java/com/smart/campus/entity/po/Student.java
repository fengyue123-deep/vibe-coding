package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 学生信息表
 * @author: FengYue
 * @date: 2026/08/22
 */
public class Student implements Serializable{
	/**
	 * 关联用户ID（sys_user.user_id，role_type=3）
	*/

	private Long userId;
	/**
	 * 学号
	*/

	private String studentNo;
	/**
	 * 所属班级ID（主修班级）
	*/

	private Long classId;
	/**
	 * 入学年份，如 2023
	*/

	private String admissionYear;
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

	public void setStudentNo(String student_no) {
		this.studentNo = student_no;
	}

	public String getStudentNo() {
		return studentNo;
	}

	public void setClassId(Long class_id) {
		this.classId = class_id;
	}

	public Long getClassId() {
		return classId;
	}

	public void setAdmissionYear(String admission_year) {
		this.admissionYear = admission_year;
	}

	public String getAdmissionYear() {
		return admissionYear;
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
		return "Student { "+"关联用户ID（sys_user.user_id，role_type=3）="+(userId == null ? "空" : userId)+",学号="+(studentNo == null ? "空" : studentNo)+",所属班级ID（主修班级）="+(classId == null ? "空" : classId)+",入学年份，如 2023="+(admissionYear == null ? "空" : admissionYear)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}