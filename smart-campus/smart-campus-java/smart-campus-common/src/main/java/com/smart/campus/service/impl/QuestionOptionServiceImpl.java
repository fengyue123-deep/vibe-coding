package com.smart.campus.service.impl;
import com.smart.campus.entity.po.QuestionOption;
import com.smart.campus.entity.query.QuestionOptionQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.QuestionOptionService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.QuestionOptionMapper;
import java.util.List;

/**
 * @Description: 题目选项表
 * @author: FengYue
 * @date: 2026/11/18
 */
@Service("questionOptionService")
public class QuestionOptionServiceImpl implements QuestionOptionService {

	@Resource
	private QuestionOptionMapper<QuestionOption,QuestionOptionQuery> questionOptionMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<QuestionOption> findListByParam(QuestionOptionQuery query){
		return this.questionOptionMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(QuestionOptionQuery query){
		return this.questionOptionMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<QuestionOption> findListByPage(QuestionOptionQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<QuestionOption> list = this.findListByParam(query);
		PaginationResultVo<QuestionOption> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(QuestionOption bean){
		return this.questionOptionMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<QuestionOption> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.questionOptionMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<QuestionOption> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.questionOptionMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据OptionId查询
	*/
	public QuestionOption getByOptionId(String optionId){
		return this.questionOptionMapper.selectByOptionId(optionId);
	}

	/**
	 * 根据QuestionId集合批量查询
	*/
	public List<QuestionOption> findListByQuestionIds(List<String> questionIds){
		if (questionIds == null || questionIds.isEmpty()){
			return java.util.Collections.emptyList();
		}
		return this.questionOptionMapper.selectByQuestionIds(questionIds);
	}

	/**
	 * 根据OptionId更新
	*/
	public Integer updateByOptionId(QuestionOption bean, String optionId){
		return this.questionOptionMapper.updateByOptionId(bean, optionId);
	}

	/**
	 * 根据OptionId删除
	*/
	public Integer deleteByOptionId(String optionId){
		return this.questionOptionMapper.deleteByOptionId(optionId);
	}

	/**
	 * 根据QuestionId删除
	*/
	public Integer deleteByQuestionId(String questionId){
		return this.questionOptionMapper.deleteByQuestionId(questionId);
	}

	/**
	 * 根据QuestionIdAndOptionLabel查询
	*/
	public QuestionOption getByQuestionIdAndOptionLabel(String questionId, String optionLabel){
		return this.questionOptionMapper.selectByQuestionIdAndOptionLabel(questionId, optionLabel);
	}

	/**
	 * 根据QuestionIdAndOptionLabel更新
	*/
	public Integer updateByQuestionIdAndOptionLabel(QuestionOption bean, String questionId, String optionLabel){
		return this.questionOptionMapper.updateByQuestionIdAndOptionLabel(bean, questionId, optionLabel);
	}

	/**
	 * 根据QuestionIdAndOptionLabel删除
	*/
	public Integer deleteByQuestionIdAndOptionLabel(String questionId, String optionLabel){
		return this.questionOptionMapper.deleteByQuestionIdAndOptionLabel(questionId, optionLabel);
	}


}