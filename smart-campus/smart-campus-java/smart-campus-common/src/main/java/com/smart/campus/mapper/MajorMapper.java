package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import com.smart.campus.entity.po.Major;

import java.util.List;
/**
 * @Description: 专业表mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface MajorMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 批量更新排序（每条记录带上排序序号）
	*/
	Integer updateSortBatch(@Param("list")List<Major> list);

	/**
	 * 按专业ID集合批量查询
	*/
	List<T> selectByMajorIds(@Param("majorIds")List<Long> majorIds);

	/**
	 * 根据MajorId查询
	*/
	T selectByMajorId(@Param("majorId")Long majorId);

	/**
	 * 根据MajorId更新
	*/
	Integer updateByMajorId(@Param("bean")T t,@Param("majorId")Long majorId);

	/**
	 * 根据MajorId删除
	*/
	Integer deleteByMajorId(@Param("majorId")Long majorId);

	/**
	 * 根据MajorCode查询
	*/
	T selectByMajorCode(@Param("majorCode")String majorCode);

	/**
	 * 根据MajorCode更新
	*/
	Integer updateByMajorCode(@Param("bean")T t,@Param("majorCode")String majorCode);

	/**
	 * 根据MajorCode删除
	*/
	Integer deleteByMajorCode(@Param("majorCode")String majorCode);

}