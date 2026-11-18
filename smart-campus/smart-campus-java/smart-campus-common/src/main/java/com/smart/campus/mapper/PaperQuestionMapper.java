package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 试卷题目关联表mapper
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface PaperQuestionMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据PaperQuestionId查询
	*/
	T selectByPaperQuestionId(@Param("paperQuestionId")String paperQuestionId);

	/**
	 * 根据PaperId批量删除
	*/
	Integer deleteByPaperId(@Param("paperId")String paperId);

	/**
	 * 根据PaperQuestionId更新
	*/
	Integer updateByPaperQuestionId(@Param("bean")T t,@Param("paperQuestionId")String paperQuestionId);

	/**
	 * 根据PaperQuestionId删除
	*/
	Integer deleteByPaperQuestionId(@Param("paperQuestionId")String paperQuestionId);

	/**
	 * 根据PaperIdAndQuestionId查询
	*/
	T selectByPaperIdAndQuestionId(@Param("paperId")String paperId, @Param("questionId")String questionId);

	/**
	 * 根据PaperIdAndQuestionId更新
	*/
	Integer updateByPaperIdAndQuestionId(@Param("bean")T t,@Param("paperId")String paperId, @Param("questionId")String questionId);

	/**
	 * 根据PaperIdAndQuestionId删除
	*/
	Integer deleteByPaperIdAndQuestionId(@Param("paperId")String paperId, @Param("questionId")String questionId);

}