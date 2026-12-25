package com.smart.campus.service.impl;
import com.smart.campus.entity.po.StudentStudyPlan;
import com.smart.campus.entity.query.StudentStudyPlanQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.StudentStudyPlanService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.StudentStudyPlanMapper;
import java.util.List;

/**
 * @Description: 学生学习计划表
 * @author: FengYue
 * @date: 2026/12/24
 */
@Service("studentStudyPlanService")
public class StudentStudyPlanServiceImpl implements StudentStudyPlanService {

	@Resource
	private StudentStudyPlanMapper<StudentStudyPlan,StudentStudyPlanQuery> studentStudyPlanMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<StudentStudyPlan> findListByParam(StudentStudyPlanQuery query){
		return this.studentStudyPlanMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(StudentStudyPlanQuery query){
		return this.studentStudyPlanMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<StudentStudyPlan> findListByPage(StudentStudyPlanQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<StudentStudyPlan> list = this.findListByParam(query);
		PaginationResultVo<StudentStudyPlan> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(StudentStudyPlan bean){
		return this.studentStudyPlanMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<StudentStudyPlan> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentStudyPlanMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<StudentStudyPlan> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentStudyPlanMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据PlanId查询
	*/
	public StudentStudyPlan getByPlanId(Long planId){
		return this.studentStudyPlanMapper.selectByPlanId(planId);
	}

	/**
	 * 根据PlanId更新
	*/
	public Integer updateByPlanId(StudentStudyPlan bean, Long planId){
		return this.studentStudyPlanMapper.updateByPlanId(bean, planId);
	}

	/**
	 * 根据PlanId删除
	*/
	public Integer deleteByPlanId(Long planId){
		return this.studentStudyPlanMapper.deleteByPlanId(planId);
	}

	/**
	 * 更新计划完成状态与完成时间
	*/
	public Integer updateCompleted(Long planId, Integer completed, java.util.Date finishTime){
		return this.studentStudyPlanMapper.updateCompletedByPlanId(planId, completed, finishTime);
	}


}