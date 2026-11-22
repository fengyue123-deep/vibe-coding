package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 菜单ID入参（删除 / 详情等按主键操作）
 */
public class SysMenuIdDTO {

    /**
     * 菜单ID
     */
    @NotNull(message = "菜单ID不能为空")
    private Long menuId;

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }
}
