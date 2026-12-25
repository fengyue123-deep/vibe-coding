package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
/**
 * @Description: 学生学习记录日志表mapper
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentLearnLogMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据Id查询
	*/
	T selectById(@Param("id")Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(@Param("bean")T t,@Param("id")Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(@Param("id")Long id);

	/**
	 * 按课时ID集合删除学习记录
	*/
	Integer deleteByLessonIds(@Param("lessonIds") List<String> lessonIds);

	/**
	 * 按日期聚合学习时长（开始时间 >= startDate，返回列：learnDate、duration）
	*/
	List<Map<String, Object>> selectDailyDuration(@Param("studentId") Long studentId,
												  @Param("startDate") String startDate);

	/**
	 * 按学习类型聚合学习时长（返回列：learnType、duration）
	*/
	List<Map<String, Object>> selectLearnTypeDuration(@Param("studentId") Long studentId);

	/**
	 * 查询有学习记录的日期集合（yyyy-MM-dd，倒序）
	*/
	List<String> selectLearnDates(@Param("studentId") Long studentId);

	/**
	 * 按日期聚合全平台学习人次（开始时间 >= startDate，返回列：learnDate、total）
	*/
	List<Map<String, Object>> selectDailyLearnCount(@Param("startDate") String startDate);

}