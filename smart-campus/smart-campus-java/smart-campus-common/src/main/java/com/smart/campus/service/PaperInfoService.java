package com.smart.campus.service;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.query.PaperInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 试卷信息表（课后习题/考试试卷）
 * @author: FengYue
 * @date: 2026/11/18
 */
public interface PaperInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<PaperInfo> findListByParam(PaperInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(PaperInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<PaperInfo> findListByPage(PaperInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(PaperInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<PaperInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<PaperInfo> listBean);

	/**
	 * 根据PaperId查询
	*/
	PaperInfo getByPaperId(String paperId);

	/**
	 * 根据PaperId更新
	*/
	Integer updateByPaperId(PaperInfo bean,String paperId);

	/**
	 * 根据PaperId删除
	*/
	Integer deleteByPaperId(String paperId);

	/**
	 * 按试卷ID集合批量查询
	*/
	List<PaperInfo> findListByPaperIds(List<String> paperIds);


}