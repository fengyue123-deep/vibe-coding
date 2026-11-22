package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.SysMenuAdminBiz;
import com.smart.campus.admin.entity.dto.SysMenuIdDTO;
import com.smart.campus.admin.entity.dto.SysMenuSaveDTO;
import com.smart.campus.admin.entity.dto.SysMenuStatusDTO;
import com.smart.campus.admin.entity.dto.SysRoleMenuSaveDTO;
import com.smart.campus.admin.entity.vo.SysMenuTreeVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 系统管理 - 权限管理接口
 * 模块前缀 sysMenu，包含菜单树维护与按角色的菜单授权。
 */
@RestController
@RequiresPermission("systemPermission")
@RequestMapping("/sysMenu")
@Validated
public class SysMenuController extends ABaseController {

    @Resource
    private SysMenuAdminBiz sysMenuAdminBiz;

    /**
     * 查询菜单树
     */
    @GetMapping("loadMenuTree")
    public ResponseVo<List<SysMenuTreeVO>> loadMenuTree() throws BusinessException {
        return getSuccessResponseVo(sysMenuAdminBiz.loadMenuTree());
    }

    /**
     * 新增菜单
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid SysMenuSaveDTO bean) throws BusinessException {
        sysMenuAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改菜单
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid SysMenuSaveDTO bean) throws BusinessException {
        sysMenuAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 启用 / 停用菜单
     */
    @PostMapping("updateStatus")
    public ResponseVo<Void> updateStatus(@RequestBody @Valid SysMenuStatusDTO bean) throws BusinessException {
        sysMenuAdminBiz.updateStatus(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除菜单
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody @Valid SysMenuIdDTO bean) throws BusinessException {
        sysMenuAdminBiz.delete(bean.getMenuId());
        return getSuccessResponseVo(null);
    }

    /**
     * 查询指定角色已授权的菜单ID
     */
    @GetMapping("getRoleMenuIds")
    public ResponseVo<List<Long>> getRoleMenuIds(@RequestParam("roleType") Integer roleType)
            throws BusinessException {
        return getSuccessResponseVo(sysMenuAdminBiz.getRoleMenuIds(roleType));
    }

    /**
     * 保存角色菜单授权（覆盖式）
     */
    @PostMapping("saveRoleMenu")
    public ResponseVo<Void> saveRoleMenu(@RequestBody @Valid SysRoleMenuSaveDTO bean) throws BusinessException {
        sysMenuAdminBiz.saveRoleMenu(bean);
        return getSuccessResponseVo(null);
    }
}
