package com.smart.campus.service.impl;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.MajorService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.MajorMapper;
import java.util.List;

/**
 * @Description: 专业表
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("majorService")
public class MajorServiceImpl implements MajorService {

	@Resource
	private MajorMapper<Major,MajorQuery> majorMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<Major> findListByParam(MajorQuery query){
		return this.majorMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(MajorQuery query){
		return this.majorMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<Major> findListByPage(MajorQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<Major> list = this.findListByParam(query);
		PaginationResultVo<Major> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(Major bean){
		return this.majorMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<Major> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.majorMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<Major> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.majorMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 按专业ID集合批量查询
	*/
	public List<Major> findListByMajorIds(List<Long> majorIds){
		if (majorIds == null || majorIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.majorMapper.selectByMajorIds(majorIds);
	}

	/**
	 * 根据MajorId查询
	*/
	public Major getByMajorId(Long majorId){
		return this.majorMapper.selectByMajorId(majorId);
	}

	/**
	 * 根据MajorId更新
	*/
	public Integer updateByMajorId(Major bean, Long majorId){
		return this.majorMapper.updateByMajorId(bean, majorId);
	}

	/**
	 * 根据MajorId删除
	*/
	public Integer deleteByMajorId(Long majorId){
		return this.majorMapper.deleteByMajorId(majorId);
	}

	/**
	 * 根据MajorCode查询
	*/
	public Major getByMajorCode(String majorCode){
		return this.majorMapper.selectByMajorCode(majorCode);
	}

	/**
	 * 根据MajorCode更新
	*/
	public Integer updateByMajorCode(Major bean, String majorCode){
		return this.majorMapper.updateByMajorCode(bean, majorCode);
	}

	/**
	 * 根据MajorCode删除
	*/
	public Integer deleteByMajorCode(String majorCode){
		return this.majorMapper.deleteByMajorCode(majorCode);
	}

	/**
	 * 批量更新排序（拖拽排序）
	*/
	public Integer updateSortBatch(List<Major> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.majorMapper.updateSortBatch(listBean);
	}


}