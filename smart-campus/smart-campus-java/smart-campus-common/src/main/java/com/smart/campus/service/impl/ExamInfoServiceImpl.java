package com.smart.campus.service.impl;
import com.smart.campus.entity.po.ExamInfo;
import com.smart.campus.entity.query.ExamInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.ExamInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.ExamInfoMapper;
import java.util.List;

/**
 * @Description: 考试信息表
 * @author: FengYue
 * @date: 2026/11/20
 */
@Service("examInfoService")
public class ExamInfoServiceImpl implements ExamInfoService {

	@Resource
	private ExamInfoMapper<ExamInfo,ExamInfoQuery> examInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<ExamInfo> findListByParam(ExamInfoQuery query){
		return this.examInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(ExamInfoQuery query){
		return this.examInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<ExamInfo> findListByPage(ExamInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<ExamInfo> list = this.findListByParam(query);
		PaginationResultVo<ExamInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(ExamInfo bean){
		return this.examInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<ExamInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.examInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<ExamInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.examInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据ExamId查询
	*/
	public ExamInfo getByExamId(String examId){
		return this.examInfoMapper.selectByExamId(examId);
	}

	/**
	 * 根据ExamId更新
	*/
	public Integer updateByExamId(ExamInfo bean, String examId){
		return this.examInfoMapper.updateByExamId(bean, examId);
	}

	/**
	 * 根据ExamId删除
	*/
	public Integer deleteByExamId(String examId){
		return this.examInfoMapper.deleteByExamId(examId);
	}

	/**
	 * 按考试ID集合批量查询
	*/
	public List<ExamInfo> findListByExamIds(List<String> examIds){
		if (examIds == null || examIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.examInfoMapper.selectByExamIds(examIds);
	}


}