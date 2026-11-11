package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 资源信息表（目录+文件统一存储）mapper
 * @author: FengYue
 * @date: 2026/11/10
 */
public interface ResourceInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据ResourceId查询
	*/
	T selectByResourceId(@Param("resourceId")String resourceId);

	/**
	 * 根据ResourceId更新
	*/
	Integer updateByResourceId(@Param("bean")T t,@Param("resourceId")String resourceId);

	/**
	 * 根据ResourceId删除
	*/
	Integer deleteByResourceId(@Param("resourceId")String resourceId);

}