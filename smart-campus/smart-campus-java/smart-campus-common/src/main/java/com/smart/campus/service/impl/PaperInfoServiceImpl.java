package com.smart.campus.service.impl;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.query.PaperInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.PaperInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.PaperInfoMapper;
import java.util.List;

/**
 * @Description: 试卷信息表（课后习题/考试试卷）
 * @author: FengYue
 * @date: 2026/11/18
 */
@Service("paperInfoService")
public class PaperInfoServiceImpl implements PaperInfoService {

	@Resource
	private PaperInfoMapper<PaperInfo,PaperInfoQuery> paperInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<PaperInfo> findListByParam(PaperInfoQuery query){
		return this.paperInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(PaperInfoQuery query){
		return this.paperInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<PaperInfo> findListByPage(PaperInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<PaperInfo> list = this.findListByParam(query);
		PaginationResultVo<PaperInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(PaperInfo bean){
		return this.paperInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<PaperInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<PaperInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.paperInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据PaperId查询
	*/
	public PaperInfo getByPaperId(String paperId){
		return this.paperInfoMapper.selectByPaperId(paperId);
	}

	/**
	 * 根据PaperId更新
	*/
	public Integer updateByPaperId(PaperInfo bean, String paperId){
		return this.paperInfoMapper.updateByPaperId(bean, paperId);
	}

	/**
	 * 根据PaperId删除
	*/
	public Integer deleteByPaperId(String paperId){
		return this.paperInfoMapper.deleteByPaperId(paperId);
	}

	/**
	 * 按试卷ID集合批量查询
	 */
	public List<PaperInfo> findListByPaperIds(List<String> paperIds){
		if (paperIds == null || paperIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.paperInfoMapper.selectByPaperIds(paperIds);
	}


}