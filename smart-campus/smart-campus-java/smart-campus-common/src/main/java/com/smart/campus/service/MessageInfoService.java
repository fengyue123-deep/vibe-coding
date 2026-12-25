package com.smart.campus.service;
import com.smart.campus.entity.po.MessageInfo;
import com.smart.campus.entity.query.MessageInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;

/**
 * @Description: 消息内容表
 * @author: FengYue
 * @date: 2026/12/25
 */
public interface MessageInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<MessageInfo> findListByParam(MessageInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(MessageInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<MessageInfo> findListByPage(MessageInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(MessageInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<MessageInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<MessageInfo> listBean);

	/**
	 * 根据MessageId查询
	*/
	MessageInfo getByMessageId(String messageId);

	/**
	 * 根据MessageId更新
	*/
	Integer updateByMessageId(MessageInfo bean,String messageId);

	/**
	 * 根据MessageId删除
	*/
	Integer deleteByMessageId(String messageId);


}