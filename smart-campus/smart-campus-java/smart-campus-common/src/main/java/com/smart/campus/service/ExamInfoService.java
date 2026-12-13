package com.smart.campus.service;
import com.smart.campus.entity.po.ExamInfo;
import com.smart.campus.entity.query.ExamInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 考试信息表
 * @author: FengYue
 * @date: 2026/11/20
 */
public interface ExamInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<ExamInfo> findListByParam(ExamInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(ExamInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<ExamInfo> findListByPage(ExamInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(ExamInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<ExamInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<ExamInfo> listBean);

	/**
	 * 根据ExamId查询
	*/
	ExamInfo getByExamId(String examId);

	/**
	 * 根据ExamId更新
	*/
	Integer updateByExamId(ExamInfo bean,String examId);

	/**
	 * 根据ExamId删除
	*/
	Integer deleteByExamId(String examId);

	/**
	 * 按考试ID集合批量查询
	*/
	List<ExamInfo> findListByExamIds(List<String> examIds);


}