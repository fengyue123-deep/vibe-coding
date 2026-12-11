package com.smart.campus.service;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.query.CourseLessonQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;
import java.util.Map;

/**
 * @Description: 课程课时表
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseLessonService {
	/**
	 * 根据条件查询列表
	*/
	List<CourseLesson> findListByParam(CourseLessonQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(CourseLessonQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<CourseLesson> findListByPage(CourseLessonQuery query);

	/**
	 * 新增
	*/
	Integer add(CourseLesson bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<CourseLesson> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<CourseLesson> listBean);

	/**
	 * 根据LessonId查询
	*/
	CourseLesson getByLessonId(String lessonId);

	/**
	 * 根据LessonId更新
	*/
	Integer updateByLessonId(CourseLesson bean,String lessonId);

	/**
	 * 根据LessonId删除
	*/
	Integer deleteByLessonId(String lessonId);

	/**
	 * 按课程ID集合统计课时数量
	*/
	List<Map<String, Object>> findCountGroupByCourseIds(List<String> courseIds);

	/**
	 * 按课程ID删除全部课时
	*/
	Integer deleteByCourseId(String courseId);

	/**
	 * 按课时ID集合删除课时
	*/
	Integer deleteByLessonIds(List<String> lessonIds);


}