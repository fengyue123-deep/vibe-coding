package com.smart.campus.service;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.query.StudentCourseProgressQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 学生课程学习进度表
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentCourseProgressService {
	/**
	 * 根据条件查询列表
	*/
	List<StudentCourseProgress> findListByParam(StudentCourseProgressQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(StudentCourseProgressQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<StudentCourseProgress> findListByPage(StudentCourseProgressQuery query);

	/**
	 * 新增
	*/
	Integer add(StudentCourseProgress bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<StudentCourseProgress> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<StudentCourseProgress> listBean);

	/**
	 * 根据Id查询
	*/
	StudentCourseProgress getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(StudentCourseProgress bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据StudentIdAndCourseId查询
	*/
	StudentCourseProgress getByStudentIdAndCourseId(Long studentId, String courseId);

	/**
	 * 根据StudentIdAndCourseId更新
	*/
	Integer updateByStudentIdAndCourseId(StudentCourseProgress bean,Long studentId, String courseId);

	/**
	 * 根据StudentIdAndCourseId删除
	*/
	Integer deleteByStudentIdAndCourseId(Long studentId, String courseId);

	/**
	 * 批量写入课程进度（存在则覆盖汇总值）
	*/
	Integer upsertBatch(List<StudentCourseProgress> listBean);

	/**
	 * 批量刷新课程进度（课程编排变更后重算，学完时间可被清空）
	*/
	Integer refreshBatch(List<StudentCourseProgress> listBean);


}