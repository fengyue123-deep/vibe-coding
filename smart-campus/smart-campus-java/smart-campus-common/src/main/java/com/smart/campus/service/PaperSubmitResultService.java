package com.smart.campus.service;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.query.PaperSubmitResultQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 作答结果表（考试结果信息/成绩汇总）
 * @author: FengYue
 * @date: 2026/12/14
 */
public interface PaperSubmitResultService {
	/**
	 * 根据条件查询列表
	*/
	List<PaperSubmitResult> findListByParam(PaperSubmitResultQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(PaperSubmitResultQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<PaperSubmitResult> findListByPage(PaperSubmitResultQuery query);

	/**
	 * 新增
	*/
	Integer add(PaperSubmitResult bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<PaperSubmitResult> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<PaperSubmitResult> listBean);

	/**
	 * 根据ResultId查询
	*/
	PaperSubmitResult getByResultId(String resultId);

	/**
	 * 根据ResultId更新
	*/
	Integer updateByResultId(PaperSubmitResult bean,String resultId);

	/**
	 * 根据ResultId删除
	*/
	Integer deleteByResultId(String resultId);

	/**
	 * 根据SubmitId查询
	*/
	PaperSubmitResult getBySubmitId(String submitId);

	/**
	 * 根据SubmitId更新
	*/
	Integer updateBySubmitId(PaperSubmitResult bean,String submitId);

	/**
	 * 根据SubmitId删除
	*/
	Integer deleteBySubmitId(String submitId);

	/**
	 * 根据SubmitId集合批量查询
	*/
	List<PaperSubmitResult> findListBySubmitIds(List<String> submitIds);


}