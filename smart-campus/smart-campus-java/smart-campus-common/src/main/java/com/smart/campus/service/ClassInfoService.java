package com.smart.campus.service;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 班级表
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface ClassInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<ClassInfo> findListByParam(ClassInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(ClassInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<ClassInfo> findListByPage(ClassInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(ClassInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<ClassInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<ClassInfo> listBean);

	/**
	 * 根据ClassId查询
	*/
	ClassInfo getByClassId(Long classId);

	/**
	 * 根据ClassId更新
	*/
	Integer updateByClassId(ClassInfo bean,Long classId);

	/**
	 * 根据ClassId删除
	*/
	Integer deleteByClassId(Long classId);

	/**
	 * 根据ClassCode查询
	*/
	ClassInfo getByClassCode(String classCode);

	/**
	 * 根据ClassCode更新
	*/
	Integer updateByClassCode(ClassInfo bean,String classCode);

	/**
	 * 根据ClassCode删除
	*/
	Integer deleteByClassCode(String classCode);

	/**
	 * 批量更新排序（拖拽排序，每条记录带排序序号）
	*/
	Integer updateSortBatch(List<ClassInfo> listBean);

	/**
	 * 按班级ID集合批量查询
	*/
	List<ClassInfo> findListByClassIds(List<Long> classIds);


}