package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 教师-班级关联表mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface TeacherClassMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据TeacherIdAndClassId查询
	*/
	T selectByTeacherIdAndClassId(@Param("teacherId")Long teacherId, @Param("classId")Long classId);

	/**
	 * 根据TeacherIdAndClassId更新
	*/
	Integer updateByTeacherIdAndClassId(@Param("bean")T t,@Param("teacherId")Long teacherId, @Param("classId")Long classId);

	/**
	 * 根据TeacherIdAndClassId删除
	*/
	Integer deleteByTeacherIdAndClassId(@Param("teacherId")Long teacherId, @Param("classId")Long classId);

	/**
	 * 根据TeacherId删除（教师带班关系全量重写时使用）
	*/
	Integer deleteByTeacherId(@Param("teacherId")Long teacherId);

}