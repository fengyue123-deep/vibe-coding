package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 用户表（管理员/教师/学生共用）查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class SysUserQuery extends BaseParam {
	/**
	 * 用户ID
	*/

	private Long userId;

	/**
	 * 登录账号
	*/

	private String username;

	private String usernameFuzzy;

	/**
	 * 登录密码（加密存储）
	*/

	private String password;

	private String passwordFuzzy;

	/**
	 * 真实姓名
	*/

	private String realName;

	private String realNameFuzzy;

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

	private String classIdFuzzy;

	/**
	 * 教师所属院系ID（仅teacher角色使用，student通过班级可推导院系）
	*/

	private Integer departmentId;

	/**
	 * 手机号
	*/

	private String phone;

	private String phoneFuzzy;

	/**
	 * 邮箱
	*/

	private String email;

	private String emailFuzzy;

	/**
	 * 头像地址
	*/

	private String avatar;

	private String avatarFuzzy;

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


	public void setUserId(Long userId) {
		this.userId = userId;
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

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public String getRealName() {
		return realName;
	}

	public void setRoleType(Integer roleType) {
		this.roleType = roleType;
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

	public void setClassId(String classId) {
		this.classId = classId;
	}

	public String getClassId() {
		return classId;
	}

	public void setDepartmentId(Integer departmentId) {
		this.departmentId = departmentId;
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

	public void setUsernameFuzzy(String usernameFuzzy) {
		this.usernameFuzzy = usernameFuzzy;
	}

	public String getUsernameFuzzy() {
		return usernameFuzzy;
	}

	public void setPasswordFuzzy(String passwordFuzzy) {
		this.passwordFuzzy = passwordFuzzy;
	}

	public String getPasswordFuzzy() {
		return passwordFuzzy;
	}

	public void setRealNameFuzzy(String realNameFuzzy) {
		this.realNameFuzzy = realNameFuzzy;
	}

	public String getRealNameFuzzy() {
		return realNameFuzzy;
	}

	public void setClassIdFuzzy(String classIdFuzzy) {
		this.classIdFuzzy = classIdFuzzy;
	}

	public String getClassIdFuzzy() {
		return classIdFuzzy;
	}

	public void setPhoneFuzzy(String phoneFuzzy) {
		this.phoneFuzzy = phoneFuzzy;
	}

	public String getPhoneFuzzy() {
		return phoneFuzzy;
	}

	public void setEmailFuzzy(String emailFuzzy) {
		this.emailFuzzy = emailFuzzy;
	}

	public String getEmailFuzzy() {
		return emailFuzzy;
	}

	public void setAvatarFuzzy(String avatarFuzzy) {
		this.avatarFuzzy = avatarFuzzy;
	}

	public String getAvatarFuzzy() {
		return avatarFuzzy;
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