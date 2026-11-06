package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 学生信息表查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class StudentQuery extends BaseParam {
	/**
	 * 关联用户ID（sys_user.user_id，role_type=3）
	*/

	private Long userId;

	/**
	 * 学号
	*/

	private String studentNo;

	private String studentNoFuzzy;

	/**
	 * 所属班级ID（主修班级）
	*/

	private Long classId;

	/**
	 * 入学年份，如 2023
	*/

	private String admissionYear;

	private String admissionYearFuzzy;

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

	public void setStudentNo(String studentNo) {
		this.studentNo = studentNo;
	}

	public String getStudentNo() {
		return studentNo;
	}

	public void setClassId(Long classId) {
		this.classId = classId;
	}

	public Long getClassId() {
		return classId;
	}

	public void setAdmissionYear(String admissionYear) {
		this.admissionYear = admissionYear;
	}

	public String getAdmissionYear() {
		return admissionYear;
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

	public void setStudentNoFuzzy(String studentNoFuzzy) {
		this.studentNoFuzzy = studentNoFuzzy;
	}

	public String getStudentNoFuzzy() {
		return studentNoFuzzy;
	}

	public void setAdmissionYearFuzzy(String admissionYearFuzzy) {
		this.admissionYearFuzzy = admissionYearFuzzy;
	}

	public String getAdmissionYearFuzzy() {
		return admissionYearFuzzy;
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