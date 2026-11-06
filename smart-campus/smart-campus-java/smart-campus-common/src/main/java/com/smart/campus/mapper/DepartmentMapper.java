package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import com.smart.campus.entity.po.Department;

import java.util.List;
/**
 * @Description: 院系表mapper
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface DepartmentMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 批量更新排序（每条记录带上排序序号）
	*/
	Integer updateSortBatch(@Param("list")List<Department> list);

	/**
	 * 根据DepartmentId查询
	*/
	T selectByDepartmentId(@Param("departmentId")Long departmentId);

	/**
	 * 根据DepartmentId更新
	*/
	Integer updateByDepartmentId(@Param("bean")T t,@Param("departmentId")Long departmentId);

	/**
	 * 根据DepartmentId删除
	*/
	Integer deleteByDepartmentId(@Param("departmentId")Long departmentId);

	/**
	 * 根据DepartmentCode查询
	*/
	T selectByDepartmentCode(@Param("departmentCode")String departmentCode);

	/**
	 * 根据DepartmentCode更新
	*/
	Integer updateByDepartmentCode(@Param("bean")T t,@Param("departmentCode")String departmentCode);

	/**
	 * 根据DepartmentCode删除
	*/
	Integer deleteByDepartmentCode(@Param("departmentCode")String departmentCode);

}