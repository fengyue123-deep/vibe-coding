package com.smart.campus.service;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 院系表
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface DepartmentService {
	/**
	 * 根据条件查询列表
	*/
	List<Department> findListByParam(DepartmentQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(DepartmentQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<Department> findListByPage(DepartmentQuery query);

	/**
	 * 新增
	*/
	Integer add(Department bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<Department> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<Department> listBean);

	/**
	 * 根据DepartmentId查询
	*/
	Department getByDepartmentId(Long departmentId);

	/**
	 * 根据DepartmentId更新
	*/
	Integer updateByDepartmentId(Department bean,Long departmentId);

	/**
	 * 根据DepartmentId删除
	*/
	Integer deleteByDepartmentId(Long departmentId);

	/**
	 * 批量更新排序
	*/
	Integer updateSortBatch(List<Department> listBean);

	/**
	 * 根据DepartmentCode查询
	*/
	Department getByDepartmentCode(String departmentCode);

	/**
	 * 根据DepartmentCode更新
	*/
	Integer updateByDepartmentCode(Department bean,String departmentCode);

	/**
	 * 根据DepartmentCode删除
	*/
	Integer deleteByDepartmentCode(String departmentCode);


}