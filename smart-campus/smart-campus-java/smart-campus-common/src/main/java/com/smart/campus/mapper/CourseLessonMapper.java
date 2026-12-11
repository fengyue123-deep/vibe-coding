package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
/**
 * @Description: 课程课时表mapper
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseLessonMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据LessonId查询
	*/
	T selectByLessonId(@Param("lessonId")String lessonId);

	/**
	 * 根据LessonId更新
	*/
	Integer updateByLessonId(@Param("bean")T t,@Param("lessonId")String lessonId);

	/**
	 * 根据LessonId删除
	*/
	Integer deleteByLessonId(@Param("lessonId")String lessonId);

	/**
	 * 按课程ID集合统计课时数量（返回列：courseId、total）
	*/
	List<Map<String, Object>> selectCountGroupByCourseIds(@Param("courseIds")List<String> courseIds);

	/**
	 * 按课程ID删除全部课时
	*/
	Integer deleteByCourseId(@Param("courseId")String courseId);

	/**
	 * 按课时ID集合删除课时
	*/
	Integer deleteByLessonIds(@Param("lessonIds")List<String> lessonIds);

}