package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 用户表（管理员/教师/学生共用）mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface SysUserMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据UserId查询
	*/
	T selectByUserId(@Param("userId")Long userId);

	/**
	 * 根据UserId更新
	*/
	Integer updateByUserId(@Param("bean")T t,@Param("userId")Long userId);

	/**
	 * 根据UserId删除
	*/
	Integer deleteByUserId(@Param("userId")Long userId);

	/**
	 * 根据Username查询
	*/
	T selectByUsername(@Param("username")String username);

	/**
	 * 根据Username更新
	*/
	Integer updateByUsername(@Param("bean")T t,@Param("username")String username);

	/**
	 * 根据Username删除
	*/
	Integer deleteByUsername(@Param("username")String username);

	/**
	 * 根据UserId集合批量查询（列表组装关联用户名，避免逐行查询）
	*/
	java.util.List<T> selectByUserIds(@Param("userIds")java.util.List<Long> userIds);

}