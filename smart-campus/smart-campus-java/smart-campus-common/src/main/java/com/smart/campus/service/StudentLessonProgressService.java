package com.smart.campus.service;
import com.smart.campus.entity.po.StudentLessonProgress;
import com.smart.campus.entity.query.StudentLessonProgressQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;
import java.util.Map;

/**
 * @Description: 学生课时学习进度表
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentLessonProgressService {
	/**
	 * 根据条件查询列表
	*/
	List<StudentLessonProgress> findListByParam(StudentLessonProgressQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(StudentLessonProgressQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<StudentLessonProgress> findListByPage(StudentLessonProgressQuery query);

	/**
	 * 新增
	*/
	Integer add(StudentLessonProgress bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<StudentLessonProgress> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<StudentLessonProgress> listBean);

	/**
	 * 根据Id查询
	*/
	StudentLessonProgress getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(StudentLessonProgress bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据StudentIdAndLessonId查询
	*/
	StudentLessonProgress getByStudentIdAndLessonId(Long studentId, String lessonId);

	/**
	 * 根据StudentIdAndLessonId更新
	*/
	Integer updateByStudentIdAndLessonId(StudentLessonProgress bean,Long studentId, String lessonId);

	/**
	 * 根据StudentIdAndLessonId删除
	*/
	Integer deleteByStudentIdAndLessonId(Long studentId, String lessonId);

	/**
	 * 批量按 (studentId, lessonId) 增量累加学习进度
	*/
	Integer upsertIncrementBatch(List<StudentLessonProgress> listBean);

	/**
	 * 按 (studentId, courseId) 组合批量聚合课时进度
	*/
	List<Map<String, Object>> findAggregateByStudentCoursePairs(List<Map<String, Object>> pairs);

	/**
	 * 按课时ID集合删除课时学习进度
	*/
	Integer deleteByLessonIds(List<String> lessonIds);


}