package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 菜单状态入参（启用 / 停用）
 */
public class SysMenuStatusDTO {

    /**
     * 菜单ID
     */
    @NotNull(message = "菜单ID不能为空")
    private Long menuId;

    /**
     * 状态：1正常 0停用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
