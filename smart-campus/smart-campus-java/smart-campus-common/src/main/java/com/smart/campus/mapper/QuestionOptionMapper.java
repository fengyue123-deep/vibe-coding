package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 题目选项表mapper
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface QuestionOptionMapper<T, P> extends BaseMapper<T, P>{

	/**
	 * 根据QuestionId集合批量查询
	*/
	List<T> selectByQuestionIds(@Param("questionIds") List<String> questionIds);
	/**
	 * 根据OptionId查询
	*/
	T selectByOptionId(@Param("optionId")String optionId);

	/**
	 * 根据OptionId更新
	*/
	Integer updateByOptionId(@Param("bean")T t,@Param("optionId")String optionId);

	/**
	 * 根据OptionId删除
	*/
	Integer deleteByOptionId(@Param("optionId")String optionId);

	/**
	 * 根据QuestionId删除
	*/
	Integer deleteByQuestionId(@Param("questionId")String questionId);

	/**
	 * 根据QuestionIdAndOptionLabel查询
	*/
	T selectByQuestionIdAndOptionLabel(@Param("questionId")String questionId, @Param("optionLabel")String optionLabel);

	/**
	 * 根据QuestionIdAndOptionLabel更新
	*/
	Integer updateByQuestionIdAndOptionLabel(@Param("bean")T t,@Param("questionId")String questionId, @Param("optionLabel")String optionLabel);

	/**
	 * 根据QuestionIdAndOptionLabel删除
	*/
	Integer deleteByQuestionIdAndOptionLabel(@Param("questionId")String questionId, @Param("optionLabel")String optionLabel);

}