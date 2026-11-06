package com.smart.campus.service;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 用户表（管理员/教师/学生共用）
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface SysUserService {
	/**
	 * 根据条件查询列表
	*/
	List<SysUser> findListByParam(SysUserQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(SysUserQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<SysUser> findListByPage(SysUserQuery query);

	/**
	 * 新增
	*/
	Integer add(SysUser bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<SysUser> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<SysUser> listBean);

	/**
	 * 根据UserId查询
	*/
	SysUser getByUserId(Long userId);

	/**
	 * 根据UserId更新
	*/
	Integer updateByUserId(SysUser bean,Long userId);

	/**
	 * 根据UserId删除
	*/
	Integer deleteByUserId(Long userId);

	/**
	 * 根据Username查询
	*/
	SysUser getByUsername(String username);

	/**
	 * 根据Username更新
	*/
	Integer updateByUsername(SysUser bean,String username);

	/**
	 * 根据Username删除
	*/
	Integer deleteByUsername(String username);

	/**
	 * 根据UserId集合批量查询
	*/
	List<SysUser> findListByUserIds(List<Long> userIds);


}