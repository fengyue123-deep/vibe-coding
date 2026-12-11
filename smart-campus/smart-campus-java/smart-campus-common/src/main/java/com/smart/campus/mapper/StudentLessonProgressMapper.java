package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
/**
 * @Description: 学生课时学习进度表mapper
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentLessonProgressMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据StudentIdAndLessonId查询
	*/
	T selectByStudentIdAndLessonId(@Param("studentId")Long studentId, @Param("lessonId")String lessonId);

	/**
	 * 根据StudentIdAndLessonId更新
	*/
	Integer updateByStudentIdAndLessonId(@Param("bean")T t,@Param("studentId")Long studentId, @Param("lessonId")String lessonId);

	/**
	 * 根据StudentIdAndLessonId删除
	*/
	Integer deleteByStudentIdAndLessonId(@Param("studentId")Long studentId, @Param("lessonId")String lessonId);

	/**
	 * 批量按 (student_id, lesson_id) 增量累加学习进度：
	 * 已存在则累加学习时长、进度/续播位置取较大值；不存在则插入
	*/
	Integer upsertIncrementBatch(@Param("list") List<T> list);

	/**
	 * 按 (student_id, course_id) 组合批量聚合课时进度：
	 * 返回每组的累计学习时长与已学完课时数
	*/
	List<Map<String, Object>> selectAggregateByStudentCoursePairs(@Param("pairs") List<Map<String, Object>> pairs);

	/**
	 * 按课时ID集合删除课时学习进度
	*/
	Integer deleteByLessonIds(@Param("lessonIds") List<String> lessonIds);

}