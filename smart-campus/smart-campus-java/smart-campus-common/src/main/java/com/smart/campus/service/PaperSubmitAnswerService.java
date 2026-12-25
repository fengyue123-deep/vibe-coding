package com.smart.campus.service;
import com.smart.campus.entity.po.PaperSubmitAnswer;
import com.smart.campus.entity.query.PaperSubmitAnswerQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.Date;
import java.util.List;

/**
 * @Description: 学生答题明细表（含自动/人工判分）
 * @author: FengYue
 * @date: 2026/12/14
 */
public interface PaperSubmitAnswerService {
	/**
	 * 根据条件查询列表
	*/
	List<PaperSubmitAnswer> findListByParam(PaperSubmitAnswerQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(PaperSubmitAnswerQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<PaperSubmitAnswer> findListByPage(PaperSubmitAnswerQuery query);

	/**
	 * 新增
	*/
	Integer add(PaperSubmitAnswer bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<PaperSubmitAnswer> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<PaperSubmitAnswer> listBean);

	/**
	 * 根据AnswerId查询
	*/
	PaperSubmitAnswer getByAnswerId(String answerId);

	/**
	 * 根据AnswerId更新
	*/
	Integer updateByAnswerId(PaperSubmitAnswer bean,String answerId);

	/**
	 * 根据AnswerId删除
	*/
	Integer deleteByAnswerId(String answerId);

	/**
	 * 根据SubmitIdAndQuestionId查询
	*/
	PaperSubmitAnswer getBySubmitIdAndQuestionId(String submitId, String questionId);

	/**
	 * 根据SubmitIdAndQuestionId更新
	*/
	Integer updateBySubmitIdAndQuestionId(PaperSubmitAnswer bean,String submitId, String questionId);

	/**
	 * 根据SubmitIdAndQuestionId删除
	*/
	Integer deleteBySubmitIdAndQuestionId(String submitId, String questionId);

	/**
	 * 根据SubmitId删除
	*/
	Integer deleteBySubmitId(String submitId);

	/**
	 * 批量批阅：一次性更新多条答题明细的得分、对错、评语与批阅人 / 时间
	*/
	Integer updateGradeBatch(List<PaperSubmitAnswer> list, Long graderId, Date gradeTime);

}