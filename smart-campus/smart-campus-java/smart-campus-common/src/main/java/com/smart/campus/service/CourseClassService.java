package com.smart.campus.service;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 课程-班级关联表（课程所属班级）
 * @author: FengYue
 * @date: 2026/11/19
 */
public interface CourseClassService {
	/**
	 * 根据条件查询列表
	*/
	List<CourseClass> findListByParam(CourseClassQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(CourseClassQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<CourseClass> findListByPage(CourseClassQuery query);

	/**
	 * 新增
	*/
	Integer add(CourseClass bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<CourseClass> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<CourseClass> listBean);

	/**
	 * 根据Id查询
	*/
	CourseClass getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(CourseClass bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据CourseIdAndClassId查询
	*/
	CourseClass getByCourseIdAndClassId(String courseId, Long classId);

	/**
	 * 根据CourseIdAndClassId更新
	*/
	Integer updateByCourseIdAndClassId(CourseClass bean,String courseId, Long classId);

	/**
	 * 根据CourseIdAndClassId删除
	*/
	Integer deleteByCourseIdAndClassId(String courseId, Long classId);

	/**
	 * 按课程ID集合批量查询
	*/
	List<CourseClass> findListByCourseIds(List<String> courseIds);

	/**
	 * 按课程ID删除全部班级关联
	*/
	Integer deleteByCourseId(String courseId);


}