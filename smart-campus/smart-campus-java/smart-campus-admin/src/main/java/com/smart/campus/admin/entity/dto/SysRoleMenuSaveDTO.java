package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 角色菜单授权入参（覆盖式保存）
 */
public class SysRoleMenuSaveDTO {

    /**
     * 角色类型：1管理员 2教师 3学生
     */
    @NotNull(message = "角色类型不能为空")
    private Integer roleType;

    /**
     * 授权菜单ID集合
     */
    private List<Long> menuIds;

    public Integer getRoleType() {
        return roleType;
    }

    public void setRoleType(Integer roleType) {
        this.roleType = roleType;
    }

    public List<Long> getMenuIds() {
        return menuIds;
    }

    public void setMenuIds(List<Long> menuIds) {
        this.menuIds = menuIds;
    }
}
