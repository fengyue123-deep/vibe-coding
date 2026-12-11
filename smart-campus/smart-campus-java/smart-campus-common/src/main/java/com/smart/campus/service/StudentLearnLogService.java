package com.smart.campus.service;
import com.smart.campus.entity.po.StudentLearnLog;
import com.smart.campus.entity.query.StudentLearnLogQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 学生学习记录日志表
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentLearnLogService {
	/**
	 * 根据条件查询列表
	*/
	List<StudentLearnLog> findListByParam(StudentLearnLogQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(StudentLearnLogQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<StudentLearnLog> findListByPage(StudentLearnLogQuery query);

	/**
	 * 新增
	*/
	Integer add(StudentLearnLog bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<StudentLearnLog> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<StudentLearnLog> listBean);

	/**
	 * 根据Id查询
	*/
	StudentLearnLog getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(StudentLearnLog bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 按课时ID集合删除学习记录
	*/
	Integer deleteByLessonIds(List<String> lessonIds);


}