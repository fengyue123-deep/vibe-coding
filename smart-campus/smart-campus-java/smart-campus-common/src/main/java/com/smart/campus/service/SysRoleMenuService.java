package com.smart.campus.service;
import com.smart.campus.entity.po.SysRoleMenu;
import com.smart.campus.entity.query.SysRoleMenuQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 角色-菜单关联表
 * @author: FengYue
 * @date: 2026/11/22
 */
public interface SysRoleMenuService {
	/**
	 * 根据条件查询列表
	*/
	List<SysRoleMenu> findListByParam(SysRoleMenuQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(SysRoleMenuQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<SysRoleMenu> findListByPage(SysRoleMenuQuery query);

	/**
	 * 新增
	*/
	Integer add(SysRoleMenu bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<SysRoleMenu> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<SysRoleMenu> listBean);

	/**
	 * 根据Id查询
	*/
	SysRoleMenu getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(SysRoleMenu bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据RoleTypeAndMenuId查询
	*/
	SysRoleMenu getByRoleTypeAndMenuId(Integer roleType, Long menuId);

	/**
	 * 根据RoleTypeAndMenuId更新
	*/
	Integer updateByRoleTypeAndMenuId(SysRoleMenu bean,Integer roleType, Long menuId);

	/**
	 * 根据RoleTypeAndMenuId删除
	*/
	Integer deleteByRoleTypeAndMenuId(Integer roleType, Long menuId);

	/**
	 * 根据RoleType删除（角色授权重置时清空）
	*/
	Integer deleteByRoleType(Integer roleType);

	/**
	 * 根据MenuId删除（菜单删除时清理授权关联）
	*/
	Integer deleteByMenuId(Long menuId);

	/**
	 * 覆盖式保存角色菜单授权：先清空该角色全部授权，再批量写入（事务内完成）
	*/
	void saveRoleMenuGrant(Integer roleType, List<Long> menuIds);


}