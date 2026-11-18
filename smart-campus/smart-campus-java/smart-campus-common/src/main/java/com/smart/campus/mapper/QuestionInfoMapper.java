package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 习题信息表mapper
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface QuestionInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据QuestionId查询
	*/
	T selectByQuestionId(@Param("questionId")String questionId);

	/**
	 * 根据QuestionId集合批量查询
	*/
	List<T> selectByQuestionIds(@Param("questionIds") List<String> questionIds);

	/**
	 * 根据QuestionId更新
	*/
	Integer updateByQuestionId(@Param("bean")T t,@Param("questionId")String questionId);

	/**
	 * 根据QuestionId删除
	*/
	Integer deleteByQuestionId(@Param("questionId")String questionId);

}