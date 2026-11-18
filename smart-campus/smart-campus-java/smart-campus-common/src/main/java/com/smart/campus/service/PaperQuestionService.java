package com.smart.campus.service;
import com.smart.campus.entity.po.PaperQuestion;
import com.smart.campus.entity.query.PaperQuestionQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 试卷题目关联表
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface PaperQuestionService {
	/**
	 * 根据条件查询列表
	*/
	List<PaperQuestion> findListByParam(PaperQuestionQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(PaperQuestionQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<PaperQuestion> findListByPage(PaperQuestionQuery query);

	/**
	 * 新增
	*/
	Integer add(PaperQuestion bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<PaperQuestion> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<PaperQuestion> listBean);

	/**
	 * 根据PaperQuestionId查询
	*/
	PaperQuestion getByPaperQuestionId(String paperQuestionId);

	/**
	 * 根据PaperId批量删除
	*/
	Integer deleteByPaperId(String paperId);

	/**
	 * 根据PaperQuestionId更新
	*/
	Integer updateByPaperQuestionId(PaperQuestion bean,String paperQuestionId);

	/**
	 * 根据PaperQuestionId删除
	*/
	Integer deleteByPaperQuestionId(String paperQuestionId);

	/**
	 * 根据PaperIdAndQuestionId查询
	*/
	PaperQuestion getByPaperIdAndQuestionId(String paperId, String questionId);

	/**
	 * 根据PaperIdAndQuestionId更新
	*/
	Integer updateByPaperIdAndQuestionId(PaperQuestion bean,String paperId, String questionId);

	/**
	 * 根据PaperIdAndQuestionId删除
	*/
	Integer deleteByPaperIdAndQuestionId(String paperId, String questionId);


}