package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 角色-菜单关联表mapper
 * @author: FengYue
 * @date: 2026/11/22
 */
public interface SysRoleMenuMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据Id查询
	*/
	T selectById(@Param("id")Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(@Param("bean")T t,@Param("id")Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(@Param("id")Long id);

	/**
	 * 根据RoleTypeAndMenuId查询
	*/
	T selectByRoleTypeAndMenuId(@Param("roleType")Integer roleType, @Param("menuId")Long menuId);

	/**
	 * 根据RoleTypeAndMenuId更新
	*/
	Integer updateByRoleTypeAndMenuId(@Param("bean")T t,@Param("roleType")Integer roleType, @Param("menuId")Long menuId);

	/**
	 * 根据RoleTypeAndMenuId删除
	*/
	Integer deleteByRoleTypeAndMenuId(@Param("roleType")Integer roleType, @Param("menuId")Long menuId);

	/**
	 * 根据RoleType删除（角色授权重置时清空）
	*/
	Integer deleteByRoleType(@Param("roleType")Integer roleType);

	/**
	 * 根据MenuId删除（菜单删除时清理授权关联）
	*/
	Integer deleteByMenuId(@Param("menuId")Long menuId);

}