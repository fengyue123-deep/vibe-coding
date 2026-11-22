package com.smart.campus.service;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.query.CourseInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 课程信息表
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<CourseInfo> findListByParam(CourseInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(CourseInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<CourseInfo> findListByPage(CourseInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(CourseInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<CourseInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<CourseInfo> listBean);

	/**
	 * 根据CourseId查询
	*/
	CourseInfo getByCourseId(String courseId);

	/**
	 * 根据CourseId更新
	*/
	Integer updateByCourseId(CourseInfo bean,String courseId);

	/**
	 * 根据CourseId删除
	*/
	Integer deleteByCourseId(String courseId);

	/**
	 * 按课程ID集合批量查询
	*/
	List<CourseInfo> findListByCourseIds(List<String> courseIds);


}