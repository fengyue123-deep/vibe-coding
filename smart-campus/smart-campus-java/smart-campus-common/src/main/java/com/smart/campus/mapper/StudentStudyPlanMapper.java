package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.Date;
/**
 * @Description: 学生学习计划表mapper
 * @author: FengYue
 * @date: 2026/12/24
 */
public interface StudentStudyPlanMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据PlanId查询
	*/
	T selectByPlanId(@Param("planId")Long planId);

	/**
	 * 根据PlanId更新
	*/
	Integer updateByPlanId(@Param("bean")T t,@Param("planId")Long planId);

	/**
	 * 根据PlanId删除
	*/
	Integer deleteByPlanId(@Param("planId")Long planId);

	/**
	 * 更新计划完成状态与完成时间
	*/
	Integer updateCompletedByPlanId(@Param("planId")Long planId,
									@Param("completed")Integer completed,
									@Param("finishTime")Date finishTime);

}