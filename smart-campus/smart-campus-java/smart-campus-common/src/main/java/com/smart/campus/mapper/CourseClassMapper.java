package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @Description: 课程-班级关联表（课程所属班级）mapper
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseClassMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据CourseIdAndClassId查询
	*/
	T selectByCourseIdAndClassId(@Param("courseId")String courseId, @Param("classId")Long classId);

	/**
	 * 根据CourseIdAndClassId更新
	*/
	Integer updateByCourseIdAndClassId(@Param("bean")T t,@Param("courseId")String courseId, @Param("classId")Long classId);

	/**
	 * 根据CourseIdAndClassId删除
	*/
	Integer deleteByCourseIdAndClassId(@Param("courseId")String courseId, @Param("classId")Long classId);

	/**
	 * 按课程ID集合批量查询
	*/
	List<T> selectByCourseIds(@Param("courseIds")List<String> courseIds);

	/**
	 * 按课程ID删除全部班级关联
	*/
	Integer deleteByCourseId(@Param("courseId")String courseId);

}