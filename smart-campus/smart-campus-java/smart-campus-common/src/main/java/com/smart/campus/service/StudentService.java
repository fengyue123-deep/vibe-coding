package com.smart.campus.service;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 学生信息表
 * @author: FengYue
 * @date: 2026/08/22
 */
public interface StudentService {
	/**
	 * 根据条件查询列表
	*/
	List<Student> findListByParam(StudentQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(StudentQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<Student> findListByPage(StudentQuery query);

	/**
	 * 新增
	*/
	Integer add(Student bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<Student> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<Student> listBean);

	/**
	 * 根据UserId查询
	*/
	Student getByUserId(Long userId);

	/**
	 * 根据UserId更新
	*/
	Integer updateByUserId(Student bean,Long userId);

	/**
	 * 根据UserId删除
	*/
	Integer deleteByUserId(Long userId);

	/**
	 * 根据StudentNo查询
	*/
	Student getByStudentNo(String studentNo);

	/**
	 * 根据StudentNo更新
	*/
	Integer updateByStudentNo(Student bean,String studentNo);

	/**
	 * 根据StudentNo删除
	*/
	Integer deleteByStudentNo(String studentNo);


}