package com.smart.campus.service;
import com.smart.campus.entity.po.TeacherDepartment;
import com.smart.campus.entity.query.TeacherDepartmentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 教师-院系关联表
 * @author: FengYue
 * @date: 2026/11/07
 */
public interface TeacherDepartmentService {
	/**
	 * 根据条件查询列表
	*/
	List<TeacherDepartment> findListByParam(TeacherDepartmentQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(TeacherDepartmentQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<TeacherDepartment> findListByPage(TeacherDepartmentQuery query);

	/**
	 * 新增
	*/
	Integer add(TeacherDepartment bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<TeacherDepartment> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<TeacherDepartment> listBean);

	/**
	 * 根据Id查询
	*/
	TeacherDepartment getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(TeacherDepartment bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据TeacherIdAndDepartmentId查询
	*/
	TeacherDepartment getByTeacherIdAndDepartmentId(Long teacherId, Long departmentId);

	/**
	 * 根据TeacherIdAndDepartmentId更新
	*/
	Integer updateByTeacherIdAndDepartmentId(TeacherDepartment bean,Long teacherId, Long departmentId);

	/**
	 * 根据TeacherIdAndDepartmentId删除
	*/
	Integer deleteByTeacherIdAndDepartmentId(Long teacherId, Long departmentId);

	/**
	 * 根据TeacherId删除（教师院系关系全量重写时使用）
	*/
	Integer deleteByTeacherId(Long teacherId);

}
