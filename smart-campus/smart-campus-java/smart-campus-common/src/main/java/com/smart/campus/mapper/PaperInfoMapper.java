package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @Description: 试卷信息表（课后习题/考试试卷）mapper
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface PaperInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据PaperId查询
	*/
	T selectByPaperId(@Param("paperId")String paperId);

	/**
	 * 根据PaperId更新
	*/
	Integer updateByPaperId(@Param("bean")T t,@Param("paperId")String paperId);

	/**
	 * 根据PaperId删除
	*/
	Integer deleteByPaperId(@Param("paperId")String paperId);

	/**
	 * 按试卷ID集合批量查询
	*/
	List<T> selectByPaperIds(@Param("paperIds")List<String> paperIds);

}