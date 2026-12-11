package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @Description: 学生课程学习进度表mapper
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentCourseProgressMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据StudentIdAndCourseId查询
	*/
	T selectByStudentIdAndCourseId(@Param("studentId")Long studentId, @Param("courseId")String courseId);

	/**
	 * 根据StudentIdAndCourseId更新
	*/
	Integer updateByStudentIdAndCourseId(@Param("bean")T t,@Param("studentId")Long studentId, @Param("courseId")String courseId);

	/**
	 * 根据StudentIdAndCourseId删除
	*/
	Integer deleteByStudentIdAndCourseId(@Param("studentId")Long studentId, @Param("courseId")String courseId);

	/**
	 * 批量写入课程进度（依赖唯一键 student_id + course_id）：
	 * 已存在则覆盖汇总值，不存在则插入
	*/
	Integer upsertBatch(@Param("list") List<T> list);

	/**
	 * 批量刷新课程进度（课程编排变更后重算）：
	 * 覆盖进度 / 学习时长 / 最近课时 / 学完时间，保留首次学习时间
	*/
	Integer refreshBatch(@Param("list") List<T> list);

}