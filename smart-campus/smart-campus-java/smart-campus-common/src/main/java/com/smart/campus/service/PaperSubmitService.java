package com.smart.campus.service;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 答题提交表（考试/课后习题通用）
 * @author: FengYue
 * @date: 2026/12/14
 */
public interface PaperSubmitService {
	/**
	 * 根据条件查询列表
	*/
	List<PaperSubmit> findListByParam(PaperSubmitQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(PaperSubmitQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<PaperSubmit> findListByPage(PaperSubmitQuery query);

	/**
	 * 新增
	*/
	Integer add(PaperSubmit bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<PaperSubmit> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<PaperSubmit> listBean);

	/**
	 * 根据SubmitId查询
	*/
	PaperSubmit getBySubmitId(String submitId);

	/**
	 * 根据SubmitId更新
	*/
	Integer updateBySubmitId(PaperSubmit bean,String submitId);

	/**
	 * 根据SubmitId删除
	*/
	Integer deleteBySubmitId(String submitId);

	/**
	 * 根据StudentIdAndExamId查询
	*/
	PaperSubmit getByStudentIdAndExamId(Long studentId, String examId);

	/**
	 * 根据StudentIdAndExamId更新
	*/
	Integer updateByStudentIdAndExamId(PaperSubmit bean,Long studentId, String examId);

	/**
	 * 根据StudentIdAndExamId删除
	*/
	Integer deleteByStudentIdAndExamId(Long studentId, String examId);

	/**
	 * 根据StudentIdAndCourseResourceId查询
	*/
	PaperSubmit getByStudentIdAndCourseResourceId(Long studentId, String courseResourceId);

	/**
	 * 根据StudentIdAndCourseResourceId更新
	*/
	Integer updateByStudentIdAndCourseResourceId(PaperSubmit bean,Long studentId, String courseResourceId);

	/**
	 * 根据StudentIdAndCourseResourceId删除
	*/
	Integer deleteByStudentIdAndCourseResourceId(Long studentId, String courseResourceId);

	/**
	 * 按学生ID与考试ID集合批量查询
	*/
	List<PaperSubmit> findListByStudentIdAndExamIds(Long studentId, List<String> examIds);

	/**
	 * 按提交ID集合批量查询
	*/
	List<PaperSubmit> findListBySubmitIds(List<String> submitIds);


}