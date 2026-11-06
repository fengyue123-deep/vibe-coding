package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 院系表
 * @author: FengYue
 * @date: 2026/08/22
 */
public class Department implements Serializable{
	/**
	 * 院系ID
	*/

	private Long departmentId;
	/**
	 * 院系编码
	*/

	private String departmentCode;
	/**
	 * 院系名称
	*/

	private String departmentName;
	/**
	 * 负责人
	*/

	private String manager;
	/**
	 * 排序
	*/

	private Integer sort;
	/**
	 * 备注
	*/

	private String remark;
	/**
	 * 状态：1正常 0停用
	*/

	@JsonIgnore
	private Integer status;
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

	public void setDepartmentId(Long department_id) {
		this.departmentId = department_id;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentCode(String department_code) {
		this.departmentCode = department_code;
	}

	public String getDepartmentCode() {
		return departmentCode;
	}

	public void setDepartmentName(String department_name) {
		this.departmentName = department_name;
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
		return "Department { "+"院系ID="+(departmentId == null ? "空" : departmentId)+",院系编码="+(departmentCode == null ? "空" : departmentCode)+",院系名称="+(departmentName == null ? "空" : departmentName)+",负责人="+(manager == null ? "空" : manager)+",排序="+(sort == null ? "空" : sort)+",备注="+(remark == null ? "空" : remark)+",状态：1正常 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}