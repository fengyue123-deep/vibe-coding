package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 菜单权限表查询对象
 * @author: FengYue
 * @date: 2026/11/22
 */
public class SysMenuQuery extends BaseParam {
	/**
	 * 菜单ID
	*/

	private Long menuId;

	/**
	 * 父级菜单ID，0为顶级
	*/

	private Long parentId;

	/**
	 * 菜单名称
	*/

	private String menuName;

	private String menuNameFuzzy;

	/**
	 * 前端路由路径
	*/

	private String path;

	private String pathFuzzy;

	/**
	 * 权限编码（菜单/按钮对应后端权限注释解值）
	*/

	private String permissionCode;

	private String permissionCodeFuzzy;

	/**
	 * 排序
	*/

	private Integer sort;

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


	public void setMenuId(Long menuId) {
		this.menuId = menuId;
	}

	public Long getMenuId() {
		return menuId;
	}

	public void setParentId(Long parentId) {
		this.parentId = parentId;
	}

	public Long getParentId() {
		return parentId;
	}

	public void setMenuName(String menuName) {
		this.menuName = menuName;
	}

	public String getMenuName() {
		return menuName;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getPath() {
		return path;
	}

	public void setPermissionCode(String permissionCode) {
		this.permissionCode = permissionCode;
	}

	public String getPermissionCode() {
		return permissionCode;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public Integer getSort() {
		return sort;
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

	public void setMenuNameFuzzy(String menuNameFuzzy) {
		this.menuNameFuzzy = menuNameFuzzy;
	}

	public String getMenuNameFuzzy() {
		return menuNameFuzzy;
	}

	public void setPathFuzzy(String pathFuzzy) {
		this.pathFuzzy = pathFuzzy;
	}

	public String getPathFuzzy() {
		return pathFuzzy;
	}

	public void setPermissionCodeFuzzy(String permissionCodeFuzzy) {
		this.permissionCodeFuzzy = permissionCodeFuzzy;
	}

	public String getPermissionCodeFuzzy() {
		return permissionCodeFuzzy;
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