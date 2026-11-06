package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 专业表查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class MajorQuery extends BaseParam {
	/**
	 * 专业ID
	*/

	private Long majorId;

	/**
	 * 专业编码
	*/

	private String majorCode;

	private String majorCodeFuzzy;

	/**
	 * 专业名称
	*/

	private String majorName;

	private String majorNameFuzzy;

	/**
	 * 所属院系ID
	*/

	private Long departmentId;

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


	public void setMajorId(Long majorId) {
		this.majorId = majorId;
	}

	public Long getMajorId() {
		return majorId;
	}

	public void setMajorCode(String majorCode) {
		this.majorCode = majorCode;
	}

	public String getMajorCode() {
		return majorCode;
	}

	public void setMajorName(String majorName) {
		this.majorName = majorName;
	}

	public String getMajorName() {
		return majorName;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public Long getDepartmentId() {
		return departmentId;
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

	public void setMajorCodeFuzzy(String majorCodeFuzzy) {
		this.majorCodeFuzzy = majorCodeFuzzy;
	}

	public String getMajorCodeFuzzy() {
		return majorCodeFuzzy;
	}

	public void setMajorNameFuzzy(String majorNameFuzzy) {
		this.majorNameFuzzy = majorNameFuzzy;
	}

	public String getMajorNameFuzzy() {
		return majorNameFuzzy;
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