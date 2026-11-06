package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 院系表查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class DepartmentQuery extends BaseParam {
	/**
	 * 院系ID
	*/

	private Long departmentId;

	/**
	 * 院系编码
	*/

	private String departmentCode;

	private String departmentCodeFuzzy;

	/**
	 * 院系名称
	*/

	private String departmentName;

	private String departmentNameFuzzy;

	/**
	 * 负责人
	*/

	private String manager;

	private String managerFuzzy;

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


	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentCode(String departmentCode) {
		this.departmentCode = departmentCode;
	}

	public String getDepartmentCode() {
		return departmentCode;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setManager(String manager) {
		this.manager = manager;
	}

	public String getManager() {
		return manager;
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

	public void setDepartmentCodeFuzzy(String departmentCodeFuzzy) {
		this.departmentCodeFuzzy = departmentCodeFuzzy;
	}

	public String getDepartmentCodeFuzzy() {
		return departmentCodeFuzzy;
	}

	public void setDepartmentNameFuzzy(String departmentNameFuzzy) {
		this.departmentNameFuzzy = departmentNameFuzzy;
	}

	public String getDepartmentNameFuzzy() {
		return departmentNameFuzzy;
	}

	public void setManagerFuzzy(String managerFuzzy) {
		this.managerFuzzy = managerFuzzy;
	}

	public String getManagerFuzzy() {
		return managerFuzzy;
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