package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @Description: 考试信息表mapper
 * @author: FengYue
 * @date: 2026/11/20
 */
public interface ExamInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据ExamId查询
	*/
	T selectByExamId(@Param("examId")String examId);

	/**
	 * 根据ExamId更新
	*/
	Integer updateByExamId(@Param("bean")T t,@Param("examId")String examId);

	/**
	 * 根据ExamId删除
	*/
	Integer deleteByExamId(@Param("examId")String examId);

	/**
	 * 根据ExamId集合批量查询
	*/
	List<T> selectByExamIds(@Param("examIds")List<String> examIds);

}