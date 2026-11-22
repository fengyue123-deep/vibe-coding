package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @Description: 课程信息表mapper
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据CourseId查询
	*/
	T selectByCourseId(@Param("courseId")String courseId);

	/**
	 * 根据CourseId更新
	*/
	Integer updateByCourseId(@Param("bean")T t,@Param("courseId")String courseId);

	/**
	 * 根据CourseId删除
	*/
	Integer deleteByCourseId(@Param("courseId")String courseId);

	/**
	 * 根据CourseId集合批量查询
	*/
	List<T> selectByCourseIds(@Param("courseIds")List<String> courseIds);

}