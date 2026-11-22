package com.smart.campus.service;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 专业表
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface MajorService {
	/**
	 * 根据条件查询列表
	*/
	List<Major> findListByParam(MajorQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(MajorQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<Major> findListByPage(MajorQuery query);

	/**
	 * 新增
	*/
	Integer add(Major bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<Major> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<Major> listBean);

	/**
	 * 按专业ID集合批量查询
	*/
	List<Major> findListByMajorIds(List<Long> majorIds);

	/**
	 * 根据MajorId查询
	*/
	Major getByMajorId(Long majorId);

	/**
	 * 根据MajorId更新
	*/
	Integer updateByMajorId(Major bean,Long majorId);

	/**
	 * 根据MajorId删除
	*/
	Integer deleteByMajorId(Long majorId);

	/**
	 * 根据MajorCode查询
	*/
	Major getByMajorCode(String majorCode);

	/**
	 * 根据MajorCode更新
	*/
	Integer updateByMajorCode(Major bean,String majorCode);

	/**
	 * 根据MajorCode删除
	*/
	Integer deleteByMajorCode(String majorCode);

	/**
	 * 批量更新排序（拖拽排序，每条记录带排序序号）
	*/
	Integer updateSortBatch(List<Major> listBean);


}