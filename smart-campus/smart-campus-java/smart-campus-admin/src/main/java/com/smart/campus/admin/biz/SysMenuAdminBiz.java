package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.SysMenuSaveDTO;
import com.smart.campus.admin.entity.dto.SysMenuStatusDTO;
import com.smart.campus.admin.entity.dto.SysRoleMenuSaveDTO;
import com.smart.campus.admin.entity.vo.SysMenuTreeVO;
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
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限管理业务编排
 * 负责菜单树组装、菜单维护（防环、权限编码唯一）、删除前子级校验，
 * 以及按角色的菜单授权（覆盖式保存，自动补全父级菜单）。
 */
@Service
public class SysMenuAdminBiz {

    /**
     * 角色类型：管理员
     */
    private static final int ROLE_ADMIN = 1;

    /**
     * 角色类型：教师（角色授权仅覆盖管理员 / 教师，学生不参与菜单授权）
     */
    private static final int ROLE_TEACHER = 2;

    /**
     * 顶级菜单的父级ID
     */
    private static final long ROOT_PARENT_ID = 0L;

    @Resource
    private SysMenuService sysMenuService;

    @Resource
    private SysRoleMenuService sysRoleMenuService;

    @Resource
    private SysUserService sysUserService;

    /**
     * 查询菜单树（按 sort、menuId 升序）
     */
    public List<SysMenuTreeVO> loadMenuTree() throws BusinessException {
        assertAdmin();
        SysMenuQuery query = new SysMenuQuery();
        query.setOrderBy("sort asc, menu_id asc");
        List<SysMenu> allMenus = sysMenuService.findListByParam(query);

        Map<Long, SysMenuTreeVO> voMap = new LinkedHashMap<>();
        for (SysMenu menu : allMenus) {
            voMap.put(menu.getMenuId(), convert(menu));
        }

        List<SysMenuTreeVO> roots = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            SysMenuTreeVO vo = voMap.get(menu.getMenuId());
            Long parentId = menu.getParentId();
            if (parentId == null || parentId == ROOT_PARENT_ID || !voMap.containsKey(parentId)) {
                roots.add(vo);
                continue;
            }
            SysMenuTreeVO parent = voMap.get(parentId);
            if (parent.getChildren() == null) {
                parent.setChildren(new ArrayList<>());
            }
            parent.getChildren().add(vo);
        }
        return roots;
    }

    /**
     * 新增菜单
     */
    public void add(SysMenuSaveDTO dto) throws BusinessException {
        assertAdmin();
        normalizeAndValidate(dto, null);
        Date now = new Date();

        SysMenu bean = new SysMenu();
        applySaveFields(bean, dto);
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        sysMenuService.add(bean);
    }

    /**
     * 修改菜单
     */
    public void update(SysMenuSaveDTO dto) throws BusinessException {
        assertAdmin();
        SysMenu exist = requireMenu(dto.getMenuId());
        normalizeAndValidate(dto, exist.getMenuId());
        forbidCycle(exist.getMenuId(), dto.getParentId());

        SysMenu bean = new SysMenu();
        applySaveFields(bean, dto);
        bean.setUpdateTime(new Date());
        sysMenuService.updateByMenuId(bean, exist.getMenuId());
    }

    /**
     * 启用 / 停用菜单
     */
    public void updateStatus(SysMenuStatusDTO dto) throws BusinessException {
        assertAdmin();
        SysMenu exist = requireMenu(dto.getMenuId());
        Integer status = dto.getStatus();
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
        SysMenu bean = new SysMenu();
        bean.setStatus(status);
        bean.setUpdateTime(new Date());
        sysMenuService.updateByMenuId(bean, exist.getMenuId());
    }

    /**
     * 删除菜单：存在子菜单时禁止删除，删除时同步清理角色授权关联
     */
    public void delete(Long menuId) throws BusinessException {
        assertAdmin();
        SysMenu exist = requireMenu(menuId);

        SysMenuQuery childQuery = new SysMenuQuery();
        childQuery.setParentId(exist.getMenuId());
        if (sysMenuService.findCountByParam(childQuery) > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "存在子菜单，请先删除子菜单");
        }

        sysRoleMenuService.deleteByMenuId(exist.getMenuId());
        sysMenuService.deleteByMenuId(exist.getMenuId());
    }

    /**
     * 查询指定角色已授权的菜单ID集合
     */
    public List<Long> getRoleMenuIds(Integer roleType) throws BusinessException {
        assertAdmin();
        validateRoleType(roleType);
        SysRoleMenuQuery query = new SysRoleMenuQuery();
        query.setRoleType(roleType);
        return sysRoleMenuService.findListByParam(query).stream()
                .map(SysRoleMenu::getMenuId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 覆盖式保存角色菜单授权
     */
    public void saveRoleMenu(SysRoleMenuSaveDTO dto) throws BusinessException {
        assertAdmin();
        validateRoleType(dto.getRoleType());

        SysMenuQuery query = new SysMenuQuery();
        query.setOrderBy("sort asc, menu_id asc");
        List<SysMenu> allMenus = sysMenuService.findListByParam(query);

        Map<Long, Long> parentMap = new HashMap<>();
        for (SysMenu menu : allMenus) {
            parentMap.put(menu.getMenuId(), menu.getParentId());
        }

        // 选中子菜单时自动补全父级，保证前端树能完整回显
        Set<Long> grantIds = new LinkedHashSet<>();
        List<Long> menuIds = dto.getMenuIds() == null ? new ArrayList<>() : dto.getMenuIds();
        for (Long menuId : menuIds) {
            if (menuId == null || !parentMap.containsKey(menuId)) {
                continue;
            }
            Long current = menuId;
            while (current != null && current != ROOT_PARENT_ID
                    && parentMap.containsKey(current) && grantIds.add(current)) {
                current = parentMap.get(current);
            }
        }
        sysRoleMenuService.saveRoleMenuGrant(dto.getRoleType(), new ArrayList<>(grantIds));
    }

    /**
     * 入参归一化与校验，excludeMenuId 为修改时的自身菜单ID
     */
    private void normalizeAndValidate(SysMenuSaveDTO dto, Long excludeMenuId) throws BusinessException {
        dto.setMenuName(trim(dto.getMenuName()));
        if (!StringUtils.hasText(dto.getMenuName())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "菜单名称不能为空");
        }
        if (dto.getMenuName().length() > 50) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "菜单名称最多 50 个字符");
        }

        dto.setPath(trim(dto.getPath()));
        if (dto.getPath() != null && dto.getPath().length() > 200) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "路由路径最多 200 个字符");
        }

        dto.setPermissionCode(trim(dto.getPermissionCode()));
        if (dto.getPermissionCode() != null && dto.getPermissionCode().length() > 100) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "权限编码最多 100 个字符");
        }
        checkPermissionCodeUnique(dto.getPermissionCode(), excludeMenuId);

        Long parentId = dto.getParentId() == null ? ROOT_PARENT_ID : dto.getParentId();
        if (parentId != ROOT_PARENT_ID) {
            SysMenu parent = sysMenuService.getByMenuId(parentId);
            if (parent == null) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上级菜单不存在");
            }
        }
        dto.setParentId(parentId);

        if (dto.getSort() == null) {
            dto.setSort(0);
        }
        if (dto.getStatus() == null) {
            dto.setStatus(1);
        }
        if (dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
    }

    /**
     * 权限编码唯一性校验（空值不校验）
     */
    private void checkPermissionCodeUnique(String permissionCode, Long excludeMenuId) throws BusinessException {
        if (!StringUtils.hasText(permissionCode)) {
            return;
        }
        SysMenuQuery query = new SysMenuQuery();
        query.setPermissionCode(permissionCode);
        boolean duplicated = sysMenuService.findListByParam(query).stream()
                .anyMatch(item -> !Objects.equals(item.getMenuId(), excludeMenuId));
        if (duplicated) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "权限编码已存在");
        }
    }

    /**
     * 防止把菜单挂到自身或其后代下形成环
     */
    private void forbidCycle(Long menuId, Long parentId) throws BusinessException {
        if (parentId == null || parentId == ROOT_PARENT_ID) {
            return;
        }
        if (Objects.equals(menuId, parentId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上级菜单不能是自身");
        }
        if (collectDescendantIds(menuId).contains(parentId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上级菜单不能是自身的子菜单");
        }
    }

    /**
     * 收集指定菜单的全部后代ID（一次性加载全表，避免循环查库）
     */
    private Set<Long> collectDescendantIds(Long menuId) {
        SysMenuQuery query = new SysMenuQuery();
        query.setOrderBy("sort asc, menu_id asc");
        Map<Long, List<Long>> childrenMap = new HashMap<>();
        for (SysMenu menu : sysMenuService.findListByParam(query)) {
            childrenMap.computeIfAbsent(menu.getParentId(), key -> new ArrayList<>()).add(menu.getMenuId());
        }

        Set<Long> descendants = new HashSet<>();
        Deque<Long> queue = new ArrayDeque<>(childrenMap.getOrDefault(menuId, new ArrayList<>()));
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (descendants.add(current)) {
                queue.addAll(childrenMap.getOrDefault(current, new ArrayList<>()));
            }
        }
        return descendants;
    }

    /**
     * 权限管理仅允许管理员操作
     */
    private void assertAdmin() throws BusinessException {
        Long userId = AdminLoginContext.getUserId();
        SysUser user = userId == null ? null : sysUserService.getByUserId(userId);
        if (user == null || !Integer.valueOf(ROLE_ADMIN).equals(user.getRoleType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "仅管理员可操作权限管理");
        }
    }

    private void validateRoleType(Integer roleType) throws BusinessException {
        if (roleType == null || roleType < ROLE_ADMIN || roleType > ROLE_TEACHER) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "角色类型不正确");
        }
    }

    private SysMenu requireMenu(Long menuId) throws BusinessException {
        if (menuId == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "菜单ID不能为空");
        }
        SysMenu po = sysMenuService.getByMenuId(menuId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "菜单不存在");
        }
        return po;
    }

    private void applySaveFields(SysMenu bean, SysMenuSaveDTO dto) {
        bean.setParentId(dto.getParentId());
        bean.setMenuName(dto.getMenuName());
        bean.setPath(dto.getPath());
        bean.setPermissionCode(dto.getPermissionCode());
        bean.setSort(dto.getSort());
        bean.setStatus(dto.getStatus());
    }

    private SysMenuTreeVO convert(SysMenu po) {
        SysMenuTreeVO vo = new SysMenuTreeVO();
        BeanUtils.copyProperties(po, vo);
        return vo;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
