package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @Description: 作答结果表（考试结果信息/成绩汇总）mapper
 * @author: FengYue
 * @date: 2026/12/14
 */
public interface PaperSubmitResultMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据ResultId查询
	*/
	T selectByResultId(@Param("resultId")String resultId);

	/**
	 * 根据ResultId更新
	*/
	Integer updateByResultId(@Param("bean")T t,@Param("resultId")String resultId);

	/**
	 * 根据ResultId删除
	*/
	Integer deleteByResultId(@Param("resultId")String resultId);

	/**
	 * 根据SubmitId查询
	*/
	T selectBySubmitId(@Param("submitId")String submitId);

	/**
	 * 根据SubmitId更新
	*/
	Integer updateBySubmitId(@Param("bean")T t,@Param("submitId")String submitId);

	/**
	 * 根据SubmitId删除
	*/
	Integer deleteBySubmitId(@Param("submitId")String submitId);

	/**
	 * 根据SubmitId集合批量查询
	*/
	List<T> selectBySubmitIds(@Param("submitIds")List<String> submitIds);

}