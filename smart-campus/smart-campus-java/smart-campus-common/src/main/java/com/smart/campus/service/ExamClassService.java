package com.smart.campus.service;
import com.smart.campus.entity.po.ExamClass;
import com.smart.campus.entity.query.ExamClassQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 考试-班级关联表
 * @author: FengYue
 * @date: 2026/11/20
 */
public interface ExamClassService {
	/**
	 * 根据条件查询列表
	*/
	List<ExamClass> findListByParam(ExamClassQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(ExamClassQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<ExamClass> findListByPage(ExamClassQuery query);

	/**
	 * 新增
	*/
	Integer add(ExamClass bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<ExamClass> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<ExamClass> listBean);

	/**
	 * 根据Id查询
	*/
	ExamClass getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(ExamClass bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据ExamIdAndClassId查询
	*/
	ExamClass getByExamIdAndClassId(String examId, Long classId);

	/**
	 * 根据ExamIdAndClassId更新
	*/
	Integer updateByExamIdAndClassId(ExamClass bean,String examId, Long classId);

	/**
	 * 根据ExamIdAndClassId删除
	*/
	Integer deleteByExamIdAndClassId(String examId, Long classId);

	/**
	 * 按考试ID集合批量查询
	*/
	List<ExamClass> findListByExamIds(List<String> examIds);

	/**
	 * 根据ExamId删除
	*/
	Integer deleteByExamId(String examId);


}