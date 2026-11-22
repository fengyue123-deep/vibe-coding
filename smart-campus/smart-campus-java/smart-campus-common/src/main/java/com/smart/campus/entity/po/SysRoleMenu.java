package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 角色-菜单关联表
 * @author: FengYue
 * @date: 2026/11/22
 */
public class SysRoleMenu implements Serializable{
	/**
	 * 主键
	*/

	private Long id;
	/**
	 * 角色类型：1管理员 2教师 3学生
	*/

	private Integer roleType;
	/**
	 * 菜单ID（sys_menu.menu_id）
	*/

	private Long menuId;
	/**
	 * 创建时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setRoleType(Integer role_type) {
		this.roleType = role_type;
	}

	public Integer getRoleType() {
		return roleType;
	}

	public void setMenuId(Long menu_id) {
		this.menuId = menu_id;
	}

	public Long getMenuId() {
		return menuId;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}
	@Override
	public String toString() {
		return "SysRoleMenu { "+"主键="+(id == null ? "空" : id)+",角色类型：1管理员 2教师 3学生="+(roleType == null ? "空" : roleType)+",菜单ID（sys_menu.menu_id）="+(menuId == null ? "空" : menuId)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}