package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.vo.AdminMenuResultVO;
import com.smart.campus.admin.entity.vo.AdminMenuVO;
import com.smart.campus.entity.po.SysMenu;
import com.smart.campus.entity.po.SysRoleMenu;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.SysMenuQuery;
import com.smart.campus.entity.query.SysRoleMenuQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.SysMenuService;
import com.smart.campus.service.SysRoleMenuService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端菜单与接口权限业务编排
 * 按当前登录用户的角色，从 sys_role_menu 取授权菜单，组装前端导航树与权限编码集合；
 * 同时提供接口级权限判断，供权限拦截器使用。
 */
@Service
public class AdminMenuBiz {

    /**
     * 角色类型：管理员
     */
    private static final int ROLE_ADMIN = 1;

    /**
     * 顶级菜单的父级ID
     */
    private static final long ROOT_PARENT_ID = 0L;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private SysMenuService sysMenuService;

    @Resource
    private SysRoleMenuService sysRoleMenuService;

    /**
     * 查询当前登录用户可见的菜单树与权限编码
     */
    public AdminMenuResultVO getCurrentUserMenus() throws BusinessException {
        SysUser user = requireLoginUser();
        List<SysMenu> menus = loadAuthorizedMenus(user.getRoleType());

        AdminMenuResultVO result = new AdminMenuResultVO();
        result.setMenus(buildTree(menus));
        result.setMenuCodes(menus.stream()
                .map(SysMenu::getPermissionCode)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList()));
        return result;
    }

    /**
     * 判断指定角色是否拥有某权限编码
     */
    public boolean hasPermission(Integer roleType, String permissionCode) {
        if (!StringUtils.hasText(permissionCode)) {
            return true;
        }
        return loadAuthorizedMenus(roleType).stream()
                .anyMatch(menu -> permissionCode.equals(menu.getPermissionCode()));
    }

    /**
     * 按角色加载已启用的授权菜单；管理员在未配置授权时兜底为全部菜单，避免误锁死
     */
    private List<SysMenu> loadAuthorizedMenus(Integer roleType) {
        SysMenuQuery menuQuery = new SysMenuQuery();
        menuQuery.setStatus(1);
        menuQuery.setOrderBy("sort asc, menu_id asc");
        List<SysMenu> allMenus = sysMenuService.findListByParam(menuQuery);

        if (roleType == null) {
            return new ArrayList<>();
        }
        Set<Long> grantedIds = new LinkedHashSet<>(getGrantedMenuIds(roleType));
        if (Integer.valueOf(ROLE_ADMIN).equals(roleType) && grantedIds.isEmpty()) {
            return allMenus;
        }
        if (grantedIds.isEmpty()) {
            return new ArrayList<>();
        }
        return allMenus.stream()
                .filter(menu -> grantedIds.contains(menu.getMenuId()))
                .collect(Collectors.toList());
    }

    /**
     * 查询指定角色已授权的菜单ID（一次性加载，避免循环查库）
     */
    private List<Long> getGrantedMenuIds(Integer roleType) {
        SysRoleMenuQuery query = new SysRoleMenuQuery();
        query.setRoleType(roleType);
        return sysRoleMenuService.findListByParam(query).stream()
                .map(SysRoleMenu::getMenuId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 平铺菜单组装为树（父级不在授权集合内的节点视为顶级，避免子菜单丢失）
     */
    private List<AdminMenuVO> buildTree(List<SysMenu> menus) {
        Map<Long, AdminMenuVO> voMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            voMap.put(menu.getMenuId(), convert(menu));
        }

        List<AdminMenuVO> roots = new ArrayList<>();
        for (SysMenu menu : menus) {
            AdminMenuVO vo = voMap.get(menu.getMenuId());
            Long parentId = menu.getParentId();
            if (parentId == null || parentId == ROOT_PARENT_ID || !voMap.containsKey(parentId)) {
                roots.add(vo);
                continue;
            }
            AdminMenuVO parent = voMap.get(parentId);
            if (parent.getChildren() == null) {
                parent.setChildren(new ArrayList<>());
            }
            parent.getChildren().add(vo);
        }
        return roots;
    }

    private SysUser requireLoginUser() throws BusinessException {
        Long userId = AdminLoginContext.getUserId();
        SysUser user = userId == null ? null : sysUserService.getByUserId(userId);
        if (user == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "登录已过期，请重新登录");
        }
        return user;
    }

    private AdminMenuVO convert(SysMenu po) {
        AdminMenuVO vo = new AdminMenuVO();
        vo.setMenuId(po.getMenuId());
        vo.setParentId(po.getParentId());
        vo.setMenuName(po.getMenuName());
        vo.setPath(po.getPath());
        vo.setPermissionCode(po.getPermissionCode());
        vo.setSort(po.getSort());
        return vo;
    }
}
