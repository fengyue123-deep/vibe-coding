package com.smart.campus.service.impl;
import com.smart.campus.entity.po.SysNotice;
import com.smart.campus.entity.query.SysNoticeQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.SysNoticeService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.SysNoticeMapper;
import java.util.List;

/**
 * @Description: 系统公告表
 * @author: FengYue
 * @date: 2026/11/22
 */
@Service("sysNoticeService")
public class SysNoticeServiceImpl implements SysNoticeService {

	@Resource
	private SysNoticeMapper<SysNotice,SysNoticeQuery> sysNoticeMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<SysNotice> findListByParam(SysNoticeQuery query){
		return this.sysNoticeMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(SysNoticeQuery query){
		return this.sysNoticeMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<SysNotice> findListByPage(SysNoticeQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<SysNotice> list = this.findListByParam(query);
		PaginationResultVo<SysNotice> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(SysNotice bean){
		return this.sysNoticeMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<SysNotice> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysNoticeMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<SysNotice> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysNoticeMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据NoticeId查询
	*/
	public SysNotice getByNoticeId(String noticeId){
		return this.sysNoticeMapper.selectByNoticeId(noticeId);
	}

	/**
	 * 根据NoticeId更新
	*/
	public Integer updateByNoticeId(SysNotice bean, String noticeId){
		return this.sysNoticeMapper.updateByNoticeId(bean, noticeId);
	}

	/**
	 * 根据NoticeId删除
	*/
	public Integer deleteByNoticeId(String noticeId){
		return this.sysNoticeMapper.deleteByNoticeId(noticeId);
	}


}