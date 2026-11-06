package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 学生信息表mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface StudentMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据StudentNo查询
	*/
	T selectByStudentNo(@Param("studentNo")String studentNo);

	/**
	 * 根据StudentNo更新
	*/
	Integer updateByStudentNo(@Param("bean")T t,@Param("studentNo")String studentNo);

	/**
	 * 根据StudentNo删除
	*/
	Integer deleteByStudentNo(@Param("studentNo")String studentNo);

}