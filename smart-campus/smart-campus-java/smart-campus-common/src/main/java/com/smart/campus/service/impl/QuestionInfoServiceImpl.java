package com.smart.campus.service.impl;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.query.QuestionInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.QuestionInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.QuestionInfoMapper;
import java.util.List;

/**
 * @Description: 习题信息表
 * @author: FengYue
 * @date: 2026/11/18
 */
@Service("questionInfoService")
public class QuestionInfoServiceImpl implements QuestionInfoService {

	@Resource
	private QuestionInfoMapper<QuestionInfo,QuestionInfoQuery> questionInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<QuestionInfo> findListByParam(QuestionInfoQuery query){
		return this.questionInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(QuestionInfoQuery query){
		return this.questionInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<QuestionInfo> findListByPage(QuestionInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<QuestionInfo> list = this.findListByParam(query);
		PaginationResultVo<QuestionInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(QuestionInfo bean){
		return this.questionInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<QuestionInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.questionInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<QuestionInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.questionInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据QuestionId查询
	*/
	public QuestionInfo getByQuestionId(String questionId){
		return this.questionInfoMapper.selectByQuestionId(questionId);
	}

	/**
	 * 根据QuestionId集合批量查询
	*/
	public List<QuestionInfo> findListByQuestionIds(List<String> questionIds){
		if (questionIds == null || questionIds.isEmpty()){
			return java.util.Collections.emptyList();
		}
		return this.questionInfoMapper.selectByQuestionIds(questionIds);
	}

	/**
	 * 根据QuestionId更新
	*/
	public Integer updateByQuestionId(QuestionInfo bean, String questionId){
		return this.questionInfoMapper.updateByQuestionId(bean, questionId);
	}

	/**
	 * 根据QuestionId删除
	*/
	public Integer deleteByQuestionId(String questionId){
		return this.questionInfoMapper.deleteByQuestionId(questionId);
	}


}