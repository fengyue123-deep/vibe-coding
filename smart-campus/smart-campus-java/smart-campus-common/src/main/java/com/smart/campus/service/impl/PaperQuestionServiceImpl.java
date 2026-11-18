package com.smart.campus.service.impl;
import com.smart.campus.entity.po.PaperQuestion;
import com.smart.campus.entity.query.PaperQuestionQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.PaperQuestionService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.PaperQuestionMapper;
import java.util.List;

/**
 * @Description: 试卷题目关联表
 * @author: FengYue
 * @date: 2026/11/18
 */
@Service("paperQuestionService")
public class PaperQuestionServiceImpl implements PaperQuestionService {

	@Resource
	private PaperQuestionMapper<PaperQuestion,PaperQuestionQuery> paperQuestionMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<PaperQuestion> findListByParam(PaperQuestionQuery query){
		return this.paperQuestionMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(PaperQuestionQuery query){
		return this.paperQuestionMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<PaperQuestion> findListByPage(PaperQuestionQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<PaperQuestion> list = this.findListByParam(query);
		PaginationResultVo<PaperQuestion> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(PaperQuestion bean){
		return this.paperQuestionMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<PaperQuestion> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperQuestionMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<PaperQuestion> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperQuestionMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据PaperQuestionId查询
	*/
	public PaperQuestion getByPaperQuestionId(String paperQuestionId){
		return this.paperQuestionMapper.selectByPaperQuestionId(paperQuestionId);
	}

	/**
	 * 根据PaperId批量删除
	*/
	public Integer deleteByPaperId(String paperId){
		return this.paperQuestionMapper.deleteByPaperId(paperId);
	}

	/**
	 * 根据PaperQuestionId更新
	*/
	public Integer updateByPaperQuestionId(PaperQuestion bean, String paperQuestionId){
		return this.paperQuestionMapper.updateByPaperQuestionId(bean, paperQuestionId);
	}

	/**
	 * 根据PaperQuestionId删除
	*/
	public Integer deleteByPaperQuestionId(String paperQuestionId){
		return this.paperQuestionMapper.deleteByPaperQuestionId(paperQuestionId);
	}

	/**
	 * 根据PaperIdAndQuestionId查询
	*/
	public PaperQuestion getByPaperIdAndQuestionId(String paperId, String questionId){
		return this.paperQuestionMapper.selectByPaperIdAndQuestionId(paperId, questionId);
	}

	/**
	 * 根据PaperIdAndQuestionId更新
	*/
	public Integer updateByPaperIdAndQuestionId(PaperQuestion bean, String paperId, String questionId){
		return this.paperQuestionMapper.updateByPaperIdAndQuestionId(bean, paperId, questionId);
	}

	/**
	 * 根据PaperIdAndQuestionId删除
	*/
	public Integer deleteByPaperIdAndQuestionId(String paperId, String questionId){
		return this.paperQuestionMapper.deleteByPaperIdAndQuestionId(paperId, questionId);
	}


}