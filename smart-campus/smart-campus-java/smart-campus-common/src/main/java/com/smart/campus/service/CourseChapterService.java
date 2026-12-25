package com.smart.campus.service;
import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.query.CourseChapterQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;
import java.util.Map;

/**
 * @Description: 课程章节表
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseChapterService {
	/**
	 * 根据条件查询列表
	*/
	List<CourseChapter> findListByParam(CourseChapterQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(CourseChapterQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<CourseChapter> findListByPage(CourseChapterQuery query);

	/**
	 * 新增
	*/
	Integer add(CourseChapter bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<CourseChapter> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<CourseChapter> listBean);

	/**
	 * 根据ChapterId查询
	*/
	CourseChapter getByChapterId(String chapterId);

	/**
	 * 根据ChapterId更新
	*/
	Integer updateByChapterId(CourseChapter bean,String chapterId);

	/**
	 * 根据ChapterId删除
	*/
	Integer deleteByChapterId(String chapterId);

	/**
	 * 按课程ID集合批量查询章节
	*/
	List<CourseChapter> findListByCourseIds(List<String> courseIds);

	/**
	 * 按课程ID集合统计章节数量
	*/
	List<Map<String, Object>> findCountGroupByCourseIds(List<String> courseIds);

	/**
	 * 按课程ID删除全部章节
	*/
	Integer deleteByCourseId(String courseId);

	/**
	 * 按章节ID集合删除章节
	*/
	Integer deleteByChapterIds(List<String> chapterIds);


}