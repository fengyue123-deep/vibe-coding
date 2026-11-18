package com.smart.campus.service;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.query.QuestionInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 习题信息表
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface QuestionInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<QuestionInfo> findListByParam(QuestionInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(QuestionInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<QuestionInfo> findListByPage(QuestionInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(QuestionInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<QuestionInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<QuestionInfo> listBean);

	/**
	 * 根据QuestionId查询
	*/
	QuestionInfo getByQuestionId(String questionId);

	/**
	 * 根据QuestionId集合批量查询
	*/
	List<QuestionInfo> findListByQuestionIds(List<String> questionIds);

	/**
	 * 根据QuestionId更新
	*/
	Integer updateByQuestionId(QuestionInfo bean,String questionId);

	/**
	 * 根据QuestionId删除
	*/
	Integer deleteByQuestionId(String questionId);


}