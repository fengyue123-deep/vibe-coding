package com.smart.campus.service;
import com.smart.campus.entity.po.SysNotice;
import com.smart.campus.entity.query.SysNoticeQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 系统公告表
 * @author: FengYue
 * @date: 2026/11/22
 */
public interface SysNoticeService {
	/**
	 * 根据条件查询列表
	*/
	List<SysNotice> findListByParam(SysNoticeQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(SysNoticeQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<SysNotice> findListByPage(SysNoticeQuery query);

	/**
	 * 新增
	*/
	Integer add(SysNotice bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<SysNotice> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<SysNotice> listBean);

	/**
	 * 根据NoticeId查询
	*/
	SysNotice getByNoticeId(String noticeId);

	/**
	 * 根据NoticeId更新
	*/
	Integer updateByNoticeId(SysNotice bean,String noticeId);

	/**
	 * 根据NoticeId删除
	*/
	Integer deleteByNoticeId(String noticeId);


}