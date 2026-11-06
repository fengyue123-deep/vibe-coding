package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 班级表mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface ClassInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据ClassId查询
	*/
	T selectByClassId(@Param("classId")Long classId);

	/**
	 * 根据ClassId更新
	*/
	Integer updateByClassId(@Param("bean")T t,@Param("classId")Long classId);

	/**
	 * 根据ClassId删除
	*/
	Integer deleteByClassId(@Param("classId")Long classId);

	/**
	 * 根据ClassCode查询
	*/
	T selectByClassCode(@Param("classCode")String classCode);

	/**
	 * 根据ClassCode更新
	*/
	Integer updateByClassCode(@Param("bean")T t,@Param("classCode")String classCode);

	/**
	 * 根据ClassCode删除
	*/
	Integer deleteByClassCode(@Param("classCode")String classCode);

}