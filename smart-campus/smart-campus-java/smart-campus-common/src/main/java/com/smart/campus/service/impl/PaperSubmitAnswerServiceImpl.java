package com.smart.campus.service.impl;
import com.smart.campus.entity.po.PaperSubmitAnswer;
import com.smart.campus.entity.query.PaperSubmitAnswerQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.PaperSubmitAnswerService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.PaperSubmitAnswerMapper;
import java.util.Date;
import java.util.List;

/**
 * @Description: 学生答题明细表（含自动/人工判分）
 * @author: FengYue
 * @date: 2026/12/14
 */
@Service("paperSubmitAnswerService")
public class PaperSubmitAnswerServiceImpl implements PaperSubmitAnswerService {

	@Resource
	private PaperSubmitAnswerMapper<PaperSubmitAnswer,PaperSubmitAnswerQuery> paperSubmitAnswerMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<PaperSubmitAnswer> findListByParam(PaperSubmitAnswerQuery query){
		return this.paperSubmitAnswerMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(PaperSubmitAnswerQuery query){
		return this.paperSubmitAnswerMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<PaperSubmitAnswer> findListByPage(PaperSubmitAnswerQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<PaperSubmitAnswer> list = this.findListByParam(query);
		PaginationResultVo<PaperSubmitAnswer> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(PaperSubmitAnswer bean){
		return this.paperSubmitAnswerMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<PaperSubmitAnswer> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperSubmitAnswerMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<PaperSubmitAnswer> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperSubmitAnswerMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据AnswerId查询
	*/
	public PaperSubmitAnswer getByAnswerId(String answerId){
		return this.paperSubmitAnswerMapper.selectByAnswerId(answerId);
	}

	/**
	 * 根据AnswerId更新
	*/
	public Integer updateByAnswerId(PaperSubmitAnswer bean, String answerId){
		return this.paperSubmitAnswerMapper.updateByAnswerId(bean, answerId);
	}

	/**
	 * 根据AnswerId删除
	*/
	public Integer deleteByAnswerId(String answerId){
		return this.paperSubmitAnswerMapper.deleteByAnswerId(answerId);
	}

	/**
	 * 根据SubmitIdAndQuestionId查询
	*/
	public PaperSubmitAnswer getBySubmitIdAndQuestionId(String submitId, String questionId){
		return this.paperSubmitAnswerMapper.selectBySubmitIdAndQuestionId(submitId, questionId);
	}

	/**
	 * 根据SubmitIdAndQuestionId更新
	*/
	public Integer updateBySubmitIdAndQuestionId(PaperSubmitAnswer bean, String submitId, String questionId){
		return this.paperSubmitAnswerMapper.updateBySubmitIdAndQuestionId(bean, submitId, questionId);
	}

	/**
	 * 根据SubmitIdAndQuestionId删除
	*/
	public Integer deleteBySubmitIdAndQuestionId(String submitId, String questionId){
		return this.paperSubmitAnswerMapper.deleteBySubmitIdAndQuestionId(submitId, questionId);
	}

	/**
	 * 根据SubmitId删除
	*/
	public Integer deleteBySubmitId(String submitId){
		return this.paperSubmitAnswerMapper.deleteBySubmitId(submitId);
	}

	/**
	 * 批量批阅：一次性更新多条答题明细的得分、对错、评语与批阅人 / 时间
	*/
	public Integer updateGradeBatch(List<PaperSubmitAnswer> list, Long graderId, Date gradeTime){
		if (list == null || list.isEmpty()){
			return 0;
		}
		return this.paperSubmitAnswerMapper.updateGradeBatch(list, graderId, gradeTime);
	}

}