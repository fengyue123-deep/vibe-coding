package com.smart.campus.service;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 课程资源关联表（视频/课件/课后习题）
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseResourceService {
	/**
	 * 根据条件查询列表
	*/
	List<CourseResource> findListByParam(CourseResourceQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(CourseResourceQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<CourseResource> findListByPage(CourseResourceQuery query);

	/**
	 * 新增
	*/
	Integer add(CourseResource bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<CourseResource> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<CourseResource> listBean);

	/**
	 * 根据Id查询
	*/
	CourseResource getById(String id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(CourseResource bean,String id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(String id);

	/**
	 * 按课程ID删除全部资源关联
	*/
	Integer deleteByCourseId(String courseId);


}