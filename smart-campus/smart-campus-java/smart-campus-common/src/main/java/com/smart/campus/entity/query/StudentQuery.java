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

	/**
	 * 关联班级ID集合（按院系 / 专业筛选时，由 Biz 先查 class_info 后传入）
	 */
	private java.util.List<Long> classIds;

	/**
	 * 所属院系ID（非 student 表字段，仅供 Biz 解析班级ID）
	 */
	private Long departmentId;

	/**
	 * 所属专业ID（非 student 表字段，仅供 Biz 解析班级ID）
	 */
	private Long majorId;

	/**
	 * 关联用户ID集合（按用户姓名 / 状态筛选时，由 Biz 先查 sys_user 后传入）
	 */
	private java.util.List<Long> userIds;

	/**
	 * 真实姓名模糊匹配（非 student 表字段，仅供 Biz 解析用户ID）
	 */
	private String realNameFuzzy;

	/**
	 * 用户状态（非 student 表字段，仅供 Biz 解析用户ID）
	 */
	private Integer status;

	public java.util.List<Long> getClassIds() {
		return classIds;
	}

	public void setClassIds(java.util.List<Long> classIds) {
		this.classIds = classIds;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public Long getMajorId() {
		return majorId;
	}

	public void setMajorId(Long majorId) {
		this.majorId = majorId;
	}

	public java.util.List<Long> getUserIds() {
		return userIds;
	}

	public void setUserIds(java.util.List<Long> userIds) {
		this.userIds = userIds;
	}

	public String getRealNameFuzzy() {
		return realNameFuzzy;
	}

	public void setRealNameFuzzy(String realNameFuzzy) {
		this.realNameFuzzy = realNameFuzzy;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

}