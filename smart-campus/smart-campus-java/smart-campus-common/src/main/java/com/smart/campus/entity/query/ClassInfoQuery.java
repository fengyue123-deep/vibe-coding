package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 班级表查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class ClassInfoQuery extends BaseParam {
	/**
	 * 班级ID
	*/

	private Long classId;

	/**
	 * 班级编码
	*/

	private String classCode;

	private String classCodeFuzzy;

	/**
	 * 班级名称
	*/

	private String className;

	private String classNameFuzzy;

	/**
	 * 所属专业ID
	*/

	private Long majorId;

	/**
	 * 所属专业ID集合（按专业批量筛选班级用）
	*/
	private java.util.List<Long> majorIds;

	/**
	 * 所属院系ID（冗余，便于按院系直接筛选）
	*/

	private Long departmentId;

	/**
	 * 年级，如 2023
	*/

	private String grade;

	private String gradeFuzzy;

	/**
	 * 班主任（sys_user.user_id，角色=教师）
	*/

	private Long headTeacherId;

	/**
	 * 班长（sys_user.user_id，角色=学生）
	*/

	private Long monitorId;

	/**
	 * 排序
	*/

	private Integer sort;

	/**
	 * 备注
	*/

	private String remark;

	private String remarkFuzzy;

	/**
	 * 状态：1正常 0停用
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


	public void setClassId(Long classId) {
		this.classId = classId;
	}

	public Long getClassId() {
		return classId;
	}

	public void setClassCode(String classCode) {
		this.classCode = classCode;
	}

	public String getClassCode() {
		return classCode;
	}

	public void setClassName(String className) {
		this.className = className;
	}

	public String getClassName() {
		return className;
	}

	public void setMajorId(Long majorId) {
		this.majorId = majorId;
	}

	public Long getMajorId() {
		return majorId;
	}

	public void setMajorIds(java.util.List<Long> majorIds) {
		this.majorIds = majorIds;
	}

	public java.util.List<Long> getMajorIds() {
		return majorIds;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	public String getGrade() {
		return grade;
	}

	public void setHeadTeacherId(Long headTeacherId) {
		this.headTeacherId = headTeacherId;
	}

	public Long getHeadTeacherId() {
		return headTeacherId;
	}

	public void setMonitorId(Long monitorId) {
		this.monitorId = monitorId;
	}

	public Long getMonitorId() {
		return monitorId;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public Integer getSort() {
		return sort;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getRemark() {
		return remark;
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

	public void setClassCodeFuzzy(String classCodeFuzzy) {
		this.classCodeFuzzy = classCodeFuzzy;
	}

	public String getClassCodeFuzzy() {
		return classCodeFuzzy;
	}

	public void setClassNameFuzzy(String classNameFuzzy) {
		this.classNameFuzzy = classNameFuzzy;
	}

	public String getClassNameFuzzy() {
		return classNameFuzzy;
	}

	public void setGradeFuzzy(String gradeFuzzy) {
		this.gradeFuzzy = gradeFuzzy;
	}

	public String getGradeFuzzy() {
		return gradeFuzzy;
	}

	public void setRemarkFuzzy(String remarkFuzzy) {
		this.remarkFuzzy = remarkFuzzy;
	}

	public String getRemarkFuzzy() {
		return remarkFuzzy;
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