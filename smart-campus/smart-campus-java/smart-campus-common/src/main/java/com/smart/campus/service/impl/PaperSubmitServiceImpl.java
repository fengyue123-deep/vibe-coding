package com.smart.campus.service.impl;

import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.mapper.PaperSubmitMapper;
import com.smart.campus.service.PaperSubmitService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 答题提交表（考试/课后习题通用）
 * @author: FengYue
 * @date: 2026/12/14
 */
@Service("paperSubmitService")
public class PaperSubmitServiceImpl implements PaperSubmitService {

	@Resource
	private PaperSubmitMapper<PaperSubmit,PaperSubmitQuery> paperSubmitMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<PaperSubmit> findListByParam(PaperSubmitQuery query){
		return this.paperSubmitMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(PaperSubmitQuery query){
		return this.paperSubmitMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<PaperSubmit> findListByPage(PaperSubmitQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<PaperSubmit> list = this.findListByParam(query);
		PaginationResultVo<PaperSubmit> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(PaperSubmit bean){
		return this.paperSubmitMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<PaperSubmit> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperSubmitMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<PaperSubmit> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperSubmitMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据SubmitId查询
	*/
	public PaperSubmit getBySubmitId(String submitId){
		return this.paperSubmitMapper.selectBySubmitId(submitId);
	}

	/**
	 * 根据SubmitId更新
	*/
	public Integer updateBySubmitId(PaperSubmit bean, String submitId){
		return this.paperSubmitMapper.updateBySubmitId(bean, submitId);
	}

	/**
	 * 根据SubmitId删除
	*/
	public Integer deleteBySubmitId(String submitId){
		return this.paperSubmitMapper.deleteBySubmitId(submitId);
	}

	/**
	 * 根据StudentIdAndExamId查询
	*/
	public PaperSubmit getByStudentIdAndExamId(Long studentId, String examId){
		return this.paperSubmitMapper.selectByStudentIdAndExamId(studentId, examId);
	}

	/**
	 * 根据StudentIdAndExamId更新
	*/
	public Integer updateByStudentIdAndExamId(PaperSubmit bean, Long studentId, String examId){
		return this.paperSubmitMapper.updateByStudentIdAndExamId(bean, studentId, examId);
	}

	/**
	 * 根据StudentIdAndExamId删除
	*/
	public Integer deleteByStudentIdAndExamId(Long studentId, String examId){
		return this.paperSubmitMapper.deleteByStudentIdAndExamId(studentId, examId);
	}

	/**
	 * 根据StudentIdAndCourseResourceId查询
	*/
	public PaperSubmit getByStudentIdAndCourseResourceId(Long studentId, String courseResourceId){
		return this.paperSubmitMapper.selectByStudentIdAndCourseResourceId(studentId, courseResourceId);
	}

	/**
	 * 根据StudentIdAndCourseResourceId更新
	*/
	public Integer updateByStudentIdAndCourseResourceId(PaperSubmit bean, Long studentId, String courseResourceId){
		return this.paperSubmitMapper.updateByStudentIdAndCourseResourceId(bean, studentId, courseResourceId);
	}

	/**
	 * 根据StudentIdAndCourseResourceId删除
	*/
	public Integer deleteByStudentIdAndCourseResourceId(Long studentId, String courseResourceId){
		return this.paperSubmitMapper.deleteByStudentIdAndCourseResourceId(studentId, courseResourceId);
	}

	/**
	 * 按学生ID与考试ID集合批量查询
	*/
	public List<PaperSubmit> findListByStudentIdAndExamIds(Long studentId, List<String> examIds){
		if (studentId == null || examIds == null || examIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.paperSubmitMapper.selectByStudentIdAndExamIds(studentId, examIds);
	}

	/**
	 * 按提交ID集合批量查询
	*/
	public List<PaperSubmit> findListBySubmitIds(List<String> submitIds){
		if (submitIds == null || submitIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.paperSubmitMapper.selectBySubmitIds(submitIds);
	}


}