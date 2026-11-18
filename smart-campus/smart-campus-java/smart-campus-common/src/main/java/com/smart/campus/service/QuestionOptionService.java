package com.smart.campus.service;
import com.smart.campus.entity.po.QuestionOption;
import com.smart.campus.entity.query.QuestionOptionQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 题目选项表
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface QuestionOptionService {
	/**
	 * 根据条件查询列表
	*/
	List<QuestionOption> findListByParam(QuestionOptionQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(QuestionOptionQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<QuestionOption> findListByPage(QuestionOptionQuery query);

	/**
	 * 新增
	*/
	Integer add(QuestionOption bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<QuestionOption> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<QuestionOption> listBean);

	/**
	 * 根据OptionId查询
	*/
	QuestionOption getByOptionId(String optionId);

	/**
	 * 根据QuestionId集合批量查询
	*/
	List<QuestionOption> findListByQuestionIds(List<String> questionIds);

	/**
	 * 根据OptionId更新
	*/
	Integer updateByOptionId(QuestionOption bean,String optionId);

	/**
	 * 根据OptionId删除
	*/
	Integer deleteByOptionId(String optionId);

	/**
	 * 根据QuestionId删除
	*/
	Integer deleteByQuestionId(String questionId);

	/**
	 * 根据QuestionIdAndOptionLabel查询
	*/
	QuestionOption getByQuestionIdAndOptionLabel(String questionId, String optionLabel);

	/**
	 * 根据QuestionIdAndOptionLabel更新
	*/
	Integer updateByQuestionIdAndOptionLabel(QuestionOption bean,String questionId, String optionLabel);

	/**
	 * 根据QuestionIdAndOptionLabel删除
	*/
	Integer deleteByQuestionIdAndOptionLabel(String questionId, String optionLabel);


}