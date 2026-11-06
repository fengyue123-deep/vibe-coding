package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 班级表
 * @author: FengYue
 * @date: 2026/08/22
 */
public class ClassInfo implements Serializable{
	/**
	 * 班级ID
	*/

	private Long classId;
	/**
	 * 班级编码
	*/

	private String classCode;
	/**
	 * 班级名称
	*/

	private String className;
	/**
	 * 所属专业ID
	*/

	private Long majorId;
	/**
	 * 所属院系ID（冗余，便于按院系直接筛选）
	*/

	private Long departmentId;
	/**
	 * 年级，如 2023
	*/

	private String grade;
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

	public void setClassId(Long class_id) {
		this.classId = class_id;
	}

	public Long getClassId() {
		return classId;
	}

	public void setClassCode(String class_code) {
		this.classCode = class_code;
	}

	public String getClassCode() {
		return classCode;
	}

	public void setClassName(String class_name) {
		this.className = class_name;
	}

	public String getClassName() {
		return className;
	}

	public void setMajorId(Long major_id) {
		this.majorId = major_id;
	}

	public Long getMajorId() {
		return majorId;
	}

	public void setDepartmentId(Long department_id) {
		this.departmentId = department_id;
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

	public void setHeadTeacherId(Long head_teacher_id) {
		this.headTeacherId = head_teacher_id;
	}

	public Long getHeadTeacherId() {
		return headTeacherId;
	}

	public void setMonitorId(Long monitor_id) {
		this.monitorId = monitor_id;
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
		return "ClassInfo { "+"班级ID="+(classId == null ? "空" : classId)+",班级编码="+(classCode == null ? "空" : classCode)+",班级名称="+(className == null ? "空" : className)+",所属专业ID="+(majorId == null ? "空" : majorId)+",所属院系ID（冗余，便于按院系直接筛选）="+(departmentId == null ? "空" : departmentId)+",年级，如 2023="+(grade == null ? "空" : grade)+",班主任（sys_user.user_id，角色=教师）="+(headTeacherId == null ? "空" : headTeacherId)+",班长（sys_user.user_id，角色=学生）="+(monitorId == null ? "空" : monitorId)+",排序="+(sort == null ? "空" : sort)+",备注="+(remark == null ? "空" : remark)+",状态：1正常 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}