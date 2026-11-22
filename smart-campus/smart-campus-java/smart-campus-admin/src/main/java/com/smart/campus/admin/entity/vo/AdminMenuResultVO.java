package com.smart.campus.admin.entity.vo;

import java.util.List;

/**
 * 当前登录用户菜单结果
 * menus 用于动态渲染导航；menuCodes 用于按钮级权限判断（与前端 hasMenuCode 对齐）。
 */
public class AdminMenuResultVO {

    /**
     * 菜单树
     */
    private List<AdminMenuVO> menus;

    /**
     * 权限编码集合
     */
    private List<String> menuCodes;

    public List<AdminMenuVO> getMenus() {
        return menus;
    }

    public void setMenus(List<AdminMenuVO> menus) {
        this.menus = menus;
    }

    public List<String> getMenuCodes() {
        return menuCodes;
    }

    public void setMenuCodes(List<String> menuCodes) {
        this.menuCodes = menuCodes;
    }
}
