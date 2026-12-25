package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
/**
 * @Description: 课程章节表mapper
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseChapterMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据ChapterId查询
	*/
	T selectByChapterId(@Param("chapterId")String chapterId);

	/**
	 * 根据ChapterId更新
	*/
	Integer updateByChapterId(@Param("bean")T t,@Param("chapterId")String chapterId);

	/**
	 * 根据ChapterId删除
	*/
	Integer deleteByChapterId(@Param("chapterId")String chapterId);

	/**
	 * 按课程ID集合批量查询章节
	*/
	List<T> selectByCourseIds(@Param("courseIds")List<String> courseIds);

	/**
	 * 按课程ID集合统计章节数量（返回列：courseId、total）
	*/
	List<Map<String, Object>> selectCountGroupByCourseIds(@Param("courseIds")List<String> courseIds);

	/**
	 * 按课程ID删除全部章节
	*/
	Integer deleteByCourseId(@Param("courseId")String courseId);

	/**
	 * 按章节ID集合删除章节
	*/
	Integer deleteByChapterIds(@Param("chapterIds")List<String> chapterIds);

}