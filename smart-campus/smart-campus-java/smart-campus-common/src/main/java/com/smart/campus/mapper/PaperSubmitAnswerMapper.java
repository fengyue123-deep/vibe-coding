package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
/**
 * @Description: 学生答题明细表（含自动/人工判分）mapper
 * @author: FengYue
 * @date: 2026/12/14
 */
public interface PaperSubmitAnswerMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据AnswerId查询
	*/
	T selectByAnswerId(@Param("answerId")String answerId);

	/**
	 * 根据AnswerId更新
	*/
	Integer updateByAnswerId(@Param("bean")T t,@Param("answerId")String answerId);

	/**
	 * 根据AnswerId删除
	*/
	Integer deleteByAnswerId(@Param("answerId")String answerId);

	/**
	 * 根据SubmitIdAndQuestionId查询
	*/
	T selectBySubmitIdAndQuestionId(@Param("submitId")String submitId, @Param("questionId")String questionId);

	/**
	 * 根据SubmitIdAndQuestionId更新
	*/
	Integer updateBySubmitIdAndQuestionId(@Param("bean")T t,@Param("submitId")String submitId, @Param("questionId")String questionId);

	/**
	 * 根据SubmitIdAndQuestionId删除
	*/
	Integer deleteBySubmitIdAndQuestionId(@Param("submitId")String submitId, @Param("questionId")String questionId);

	/**
	 * 根据SubmitId删除
	*/
	Integer deleteBySubmitId(@Param("submitId")String submitId);

	/**
	 * 批量批阅：一次性更新多条答题明细的得分、对错、评语与批阅人 / 时间
	*/
	Integer updateGradeBatch(@Param("list")List<T> list,
			@Param("graderId")Long graderId,
			@Param("gradeTime")Date gradeTime);

}