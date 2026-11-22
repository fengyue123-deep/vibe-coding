package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 菜单权限表
 * @author: FengYue
 * @date: 2026/11/22
 */
public class SysMenu implements Serializable{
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
	/**
	 * 前端路由路径
	*/

	private String path;
	/**
	 * 权限编码（菜单/按钮对应后端权限注释解值）
	*/

	private String permissionCode;
	/**
	 * 排序
	*/

	private Integer sort;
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

	public void setMenuId(Long menu_id) {
		this.menuId = menu_id;
	}

	public Long getMenuId() {
		return menuId;
	}

	public void setParentId(Long parent_id) {
		this.parentId = parent_id;
	}

	public Long getParentId() {
		return parentId;
	}

	public void setMenuName(String menu_name) {
		this.menuName = menu_name;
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

	public void setPermissionCode(String permission_code) {
		this.permissionCode = permission_code;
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
		return "SysMenu { "+"菜单ID="+(menuId == null ? "空" : menuId)+",父级菜单ID，0为顶级="+(parentId == null ? "空" : parentId)+",菜单名称="+(menuName == null ? "空" : menuName)+",前端路由路径="+(path == null ? "空" : path)+",权限编码（菜单/按钮对应后端权限注释解值）="+(permissionCode == null ? "空" : permissionCode)+",排序="+(sort == null ? "空" : sort)+",状态：1正常 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}