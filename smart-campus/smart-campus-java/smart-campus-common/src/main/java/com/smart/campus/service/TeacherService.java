package com.smart.campus.service;
import com.smart.campus.entity.po.Teacher;
import com.smart.campus.entity.query.TeacherQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 教师信息表
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface TeacherService {
	/**
	 * 根据条件查询列表
	*/
	List<Teacher> findListByParam(TeacherQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(TeacherQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<Teacher> findListByPage(TeacherQuery query);

	/**
	 * 新增
	*/
	Integer add(Teacher bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<Teacher> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<Teacher> listBean);

	/**
	 * 根据UserId查询
	*/
	Teacher getByUserId(Long userId);

	/**
	 * 根据UserId更新
	*/
	Integer updateByUserId(Teacher bean,Long userId);

	/**
	 * 根据UserId删除
	*/
	Integer deleteByUserId(Long userId);

	/**
	 * 根据TeacherNo查询
	*/
	Teacher getByTeacherNo(String teacherNo);

	/**
	 * 根据TeacherNo更新
	*/
	Integer updateByTeacherNo(Teacher bean,String teacherNo);

	/**
	 * 根据TeacherNo删除
	*/
	Integer deleteByTeacherNo(String teacherNo);


}