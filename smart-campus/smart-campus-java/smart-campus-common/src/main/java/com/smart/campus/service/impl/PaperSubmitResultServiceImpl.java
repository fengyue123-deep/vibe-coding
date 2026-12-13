package com.smart.campus.service.impl;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.query.PaperSubmitResultQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.PaperSubmitResultService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.PaperSubmitResultMapper;
import java.util.List;

/**
 * @Description: 作答结果表（考试结果信息/成绩汇总）
 * @author: FengYue
 * @date: 2026/12/14
 */
@Service("paperSubmitResultService")
public class PaperSubmitResultServiceImpl implements PaperSubmitResultService {

	@Resource
	private PaperSubmitResultMapper<PaperSubmitResult,PaperSubmitResultQuery> paperSubmitResultMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<PaperSubmitResult> findListByParam(PaperSubmitResultQuery query){
		return this.paperSubmitResultMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(PaperSubmitResultQuery query){
		return this.paperSubmitResultMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<PaperSubmitResult> findListByPage(PaperSubmitResultQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<PaperSubmitResult> list = this.findListByParam(query);
		PaginationResultVo<PaperSubmitResult> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(PaperSubmitResult bean){
		return this.paperSubmitResultMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<PaperSubmitResult> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperSubmitResultMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<PaperSubmitResult> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperSubmitResultMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据ResultId查询
	*/
	public PaperSubmitResult getByResultId(String resultId){
		return this.paperSubmitResultMapper.selectByResultId(resultId);
	}

	/**
	 * 根据ResultId更新
	*/
	public Integer updateByResultId(PaperSubmitResult bean, String resultId){
		return this.paperSubmitResultMapper.updateByResultId(bean, resultId);
	}

	/**
	 * 根据ResultId删除
	*/
	public Integer deleteByResultId(String resultId){
		return this.paperSubmitResultMapper.deleteByResultId(resultId);
	}

	/**
	 * 根据SubmitId查询
	*/
	public PaperSubmitResult getBySubmitId(String submitId){
		return this.paperSubmitResultMapper.selectBySubmitId(submitId);
	}

	/**
	 * 根据SubmitId更新
	*/
	public Integer updateBySubmitId(PaperSubmitResult bean, String submitId){
		return this.paperSubmitResultMapper.updateBySubmitId(bean, submitId);
	}

	/**
	 * 根据SubmitId删除
	*/
	public Integer deleteBySubmitId(String submitId){
		return this.paperSubmitResultMapper.deleteBySubmitId(submitId);
	}

	/**
	 * 根据SubmitId集合批量查询
	*/
	public List<PaperSubmitResult> findListBySubmitIds(List<String> submitIds){
		if (submitIds == null || submitIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.paperSubmitResultMapper.selectBySubmitIds(submitIds);
	}


}