package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 用户表（管理员/教师/学生共用）
 * @author: FengYue
 * @date: 2026/08/22
 */
public class SysUser implements Serializable{
	/**
	 * 用户ID
	*/

	private Long userId;
	/**
	 * 登录账号
	*/

	private String username;
	/**
	 * 登录密码（加密存储）
	*/

	private String password;
	/**
	 * 真实姓名
	*/

	private String realName;
	/**
	 * 角色类型：1管理员 2教师 3学生
	*/

	private Integer roleType;
	/**
	 * 性别：1男 2女 0未知
	*/

	private Integer gender;
	/**
	 * 学生所属班级ID，老师所属班级多个ID用逗号隔开
	*/

	private String classId;
	/**
	 * 教师所属院系ID（仅teacher角色使用，student通过班级可推导院系）
	*/

	private Integer departmentId;
	/**
	 * 手机号
	*/

	private String phone;
	/**
	 * 邮箱
	*/

	private String email;
	/**
	 * 头像地址
	*/

	private String avatar;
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

	public void setUserId(Long user_id) {
		this.userId = user_id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getUsername() {
		return username;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPassword() {
		return password;
	}

	public void setRealName(String real_name) {
		this.realName = real_name;
	}

	public String getRealName() {
		return realName;
	}

	public void setRoleType(Integer role_type) {
		this.roleType = role_type;
	}

	public Integer getRoleType() {
		return roleType;
	}

	public void setGender(Integer gender) {
		this.gender = gender;
	}

	public Integer getGender() {
		return gender;
	}

	public void setClassId(String class_id) {
		this.classId = class_id;
	}

	public String getClassId() {
		return classId;
	}

	public void setDepartmentId(Integer department_id) {
		this.departmentId = department_id;
	}

	public Integer getDepartmentId() {
		return departmentId;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getPhone() {
		return phone;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEmail() {
		return email;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public String getAvatar() {
		return avatar;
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
		return "SysUser { "+"用户ID="+(userId == null ? "空" : userId)+",登录账号="+(username == null ? "空" : username)+",登录密码（加密存储）="+(password == null ? "空" : password)+",真实姓名="+(realName == null ? "空" : realName)+",角色类型：1管理员 2教师 3学生="+(roleType == null ? "空" : roleType)+",性别：1男 2女 0未知="+(gender == null ? "空" : gender)+",学生所属班级ID，老师所属班级多个ID用逗号隔开="+(classId == null ? "空" : classId)+",教师所属院系ID（仅teacher角色使用，student通过班级可推导院系）="+(departmentId == null ? "空" : departmentId)+",手机号="+(phone == null ? "空" : phone)+",邮箱="+(email == null ? "空" : email)+",头像地址="+(avatar == null ? "空" : avatar)+",状态：1正常 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}