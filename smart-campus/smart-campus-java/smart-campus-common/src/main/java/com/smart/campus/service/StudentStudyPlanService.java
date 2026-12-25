package com.smart.campus.service;
import com.smart.campus.entity.po.StudentStudyPlan;
import com.smart.campus.entity.query.StudentStudyPlanQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 学生学习计划表
 * @author: FengYue
 * @date: 2026/12/24
 */
public interface StudentStudyPlanService {
	/**
	 * 根据条件查询列表
	*/
	List<StudentStudyPlan> findListByParam(StudentStudyPlanQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(StudentStudyPlanQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<StudentStudyPlan> findListByPage(StudentStudyPlanQuery query);

	/**
	 * 新增
	*/
	Integer add(StudentStudyPlan bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<StudentStudyPlan> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<StudentStudyPlan> listBean);

	/**
	 * 根据PlanId查询
	*/
	StudentStudyPlan getByPlanId(Long planId);

	/**
	 * 根据PlanId更新
	*/
	Integer updateByPlanId(StudentStudyPlan bean,Long planId);

	/**
	 * 根据PlanId删除
	*/
	Integer deleteByPlanId(Long planId);

	/**
	 * 更新计划完成状态与完成时间
	*/
	Integer updateCompleted(Long planId, Integer completed, java.util.Date finishTime);


}