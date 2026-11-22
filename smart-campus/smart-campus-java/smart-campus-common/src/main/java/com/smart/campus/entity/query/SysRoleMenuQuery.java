package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 角色-菜单关联表查询对象
 * @author: FengYue
 * @date: 2026/11/22
 */
public class SysRoleMenuQuery extends BaseParam {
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

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;


	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setRoleType(Integer roleType) {
		this.roleType = roleType;
	}

	public Integer getRoleType() {
		return roleType;
	}

	public void setMenuId(Long menuId) {
		this.menuId = menuId;
	}

	public Long getMenuId() {
		return menuId;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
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

}