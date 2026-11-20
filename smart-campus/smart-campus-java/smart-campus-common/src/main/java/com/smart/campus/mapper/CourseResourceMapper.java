package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 课程资源关联表（视频/课件/课后习题）mapper
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseResourceMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据Id查询
	*/
	T selectById(@Param("id")String id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(@Param("bean")T t,@Param("id")String id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(@Param("id")String id);

	/**
	 * 按课程ID删除全部资源关联
	*/
	Integer deleteByCourseId(@Param("courseId")String courseId);

}