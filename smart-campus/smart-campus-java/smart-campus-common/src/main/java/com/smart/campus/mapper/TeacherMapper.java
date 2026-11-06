package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 教师信息表mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface TeacherMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据TeacherNo查询
	*/
	T selectByTeacherNo(@Param("teacherNo")String teacherNo);

	/**
	 * 根据TeacherNo更新
	*/
	Integer updateByTeacherNo(@Param("bean")T t,@Param("teacherNo")String teacherNo);

	/**
	 * 根据TeacherNo删除
	*/
	Integer deleteByTeacherNo(@Param("teacherNo")String teacherNo);

}