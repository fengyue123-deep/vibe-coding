package com.smart.campus.admin.entity.vo;

import java.util.List;

/**
 * 当前登录用户可见菜单节点
 * 供前端动态渲染导航，only 返回展示所需字段。
 */
public class AdminMenuVO {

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
     * 权限编码
     */
    private String permissionCode;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 子菜单
     */
    private List<AdminMenuVO> children;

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

    public List<AdminMenuVO> getChildren() {
        return children;
    }

    public void setChildren(List<AdminMenuVO> children) {
        this.children = children;
    }
}
