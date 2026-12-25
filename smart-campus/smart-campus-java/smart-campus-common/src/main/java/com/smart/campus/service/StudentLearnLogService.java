package com.smart.campus.service;
import com.smart.campus.entity.po.StudentLearnLog;
import com.smart.campus.entity.query.StudentLearnLogQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;
import java.util.Map;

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

	/**
	 * 按日期聚合学习时长（开始时间 >= startDate，返回列：learnDate、duration）
	*/
	List<Map<String, Object>> findDailyDuration(Long studentId, String startDate);

	/**
	 * 按学习类型聚合学习时长（返回列：learnType、duration）
	*/
	List<Map<String, Object>> findLearnTypeDuration(Long studentId);

	/**
	 * 查询有学习记录的日期集合（yyyy-MM-dd，倒序）
	*/
	List<String> findLearnDates(Long studentId);

	/**
	 * 按日期聚合全平台学习人次（开始时间 >= startDate，返回列：learnDate、total）
	*/
	List<Map<String, Object>> findDailyLearnCount(String startDate);


}