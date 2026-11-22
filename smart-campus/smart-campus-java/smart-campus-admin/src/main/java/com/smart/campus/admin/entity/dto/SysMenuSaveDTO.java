package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 菜单写操作入参（新增 / 修改共用）
 * menuId 仅在修改时必填；parentId 为 0 表示顶级菜单。
 */
public class SysMenuSaveDTO {

    /**
     * 菜单ID
     */
    private Long menuId;

    /**
     * 父级菜单ID，0为顶级
     */
    @NotNull(message = "请选择上级菜单")
    private Long parentId;

    /**
     * 菜单名称
     */
    @NotBlank(message = "菜单名称不能为空")
    private String menuName;

    /**
     * 前端路由路径
     */
    private String path;

    /**
     * 权限编码（与后端权限注解值一一对应）
     */
    private String permissionCode;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态：1正常 0停用
     */
    private Integer status;

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
