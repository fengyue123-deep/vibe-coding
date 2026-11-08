package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 教师-院系关联表mapper
 * @author: FengYue
 * @date: 2026/11/07
 */
public interface TeacherDepartmentMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据TeacherIdAndDepartmentId查询
	*/
	T selectByTeacherIdAndDepartmentId(@Param("teacherId")Long teacherId, @Param("departmentId")Long departmentId);

	/**
	 * 根据TeacherIdAndDepartmentId更新
	*/
	Integer updateByTeacherIdAndDepartmentId(@Param("bean")T t,@Param("teacherId")Long teacherId, @Param("departmentId")Long departmentId);

	/**
	 * 根据TeacherIdAndDepartmentId删除
	*/
	Integer deleteByTeacherIdAndDepartmentId(@Param("teacherId")Long teacherId, @Param("departmentId")Long departmentId);

	/**
	 * 根据TeacherId删除（教师院系关系全量重写时使用）
	*/
	Integer deleteByTeacherId(@Param("teacherId")Long teacherId);

}
