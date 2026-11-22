package com.smart.campus.service;
import com.smart.campus.entity.po.SysMenu;
import com.smart.campus.entity.query.SysMenuQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 菜单权限表
 * @author: FengYue
 * @date: 2026/11/22
 */
public interface SysMenuService {
	/**
	 * 根据条件查询列表
	*/
	List<SysMenu> findListByParam(SysMenuQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(SysMenuQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<SysMenu> findListByPage(SysMenuQuery query);

	/**
	 * 新增
	*/
	Integer add(SysMenu bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<SysMenu> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<SysMenu> listBean);

	/**
	 * 根据MenuId查询
	*/
	SysMenu getByMenuId(Long menuId);

	/**
	 * 根据MenuId更新
	*/
	Integer updateByMenuId(SysMenu bean,Long menuId);

	/**
	 * 根据MenuId删除
	*/
	Integer deleteByMenuId(Long menuId);


}