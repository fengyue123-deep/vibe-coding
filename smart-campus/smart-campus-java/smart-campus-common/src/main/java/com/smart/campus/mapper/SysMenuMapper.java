package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 菜单权限表mapper
 * @author: FengYue
 * @date: 2026/11/22
 */
public interface SysMenuMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据MenuId查询
	*/
	T selectByMenuId(@Param("menuId")Long menuId);

	/**
	 * 根据MenuId更新
	*/
	Integer updateByMenuId(@Param("bean")T t,@Param("menuId")Long menuId);

	/**
	 * 根据MenuId删除
	*/
	Integer deleteByMenuId(@Param("menuId")Long menuId);

}