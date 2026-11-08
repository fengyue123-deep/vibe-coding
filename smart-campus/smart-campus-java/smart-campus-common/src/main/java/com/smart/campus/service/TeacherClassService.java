package com.smart.campus.service;
import com.smart.campus.entity.po.TeacherClass;
import com.smart.campus.entity.query.TeacherClassQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 教师-班级关联表
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface TeacherClassService {
	/**
	 * 根据条件查询列表
	*/
	List<TeacherClass> findListByParam(TeacherClassQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(TeacherClassQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<TeacherClass> findListByPage(TeacherClassQuery query);

	/**
	 * 新增
	*/
	Integer add(TeacherClass bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<TeacherClass> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<TeacherClass> listBean);

	/**
	 * 根据Id查询
	*/
	TeacherClass getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(TeacherClass bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据TeacherIdAndClassId查询
	*/
	TeacherClass getByTeacherIdAndClassId(Long teacherId, Long classId);

	/**
	 * 根据TeacherIdAndClassId更新
	*/
	Integer updateByTeacherIdAndClassId(TeacherClass bean,Long teacherId, Long classId);

	/**
	 * 根据TeacherIdAndClassId删除
	*/
	Integer deleteByTeacherIdAndClassId(Long teacherId, Long classId);

	/**
	 * 根据TeacherId删除（教师带班关系全量重写时使用）
	*/
	Integer deleteByTeacherId(Long teacherId);


}