package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 专业表
 * @author: FengYue
 * @date: 2026/08/22
 */
public class Major implements Serializable{
	/**
	 * 专业ID
	*/

	private Long majorId;
	/**
	 * 专业编码
	*/

	private String majorCode;
	/**
	 * 专业名称
	*/

	private String majorName;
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

	public void setMajorId(Long major_id) {
		this.majorId = major_id;
	}

	public Long getMajorId() {
		return majorId;
	}

	public void setMajorCode(String major_code) {
		this.majorCode = major_code;
	}

	public String getMajorCode() {
		return majorCode;
	}

	public void setMajorName(String major_name) {
		this.majorName = major_name;
	}

	public String getMajorName() {
		return majorName;
	}

	public void setDepartmentId(Long department_id) {
		this.departmentId = department_id;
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
		return "Major { "+"专业ID="+(majorId == null ? "空" : majorId)+",专业编码="+(majorCode == null ? "空" : majorCode)+",专业名称="+(majorName == null ? "空" : majorName)+",所属院系ID="+(departmentId == null ? "空" : departmentId)+",排序="+(sort == null ? "空" : sort)+",备注="+(remark == null ? "空" : remark)+",状态：1正常 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}