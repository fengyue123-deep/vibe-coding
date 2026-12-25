package com.smart.campus.service;
import com.smart.campus.entity.po.MessageReceive;
import com.smart.campus.entity.query.MessageReceiveQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 消息接收表
 * @author: FengYue
 * @date: 2026/12/25
 */
public interface MessageReceiveService {
	/**
	 * 根据条件查询列表
	*/
	List<MessageReceive> findListByParam(MessageReceiveQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(MessageReceiveQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<MessageReceive> findListByPage(MessageReceiveQuery query);

	/**
	 * 新增
	*/
	Integer add(MessageReceive bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<MessageReceive> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<MessageReceive> listBean);

	/**
	 * 根据Id查询
	*/
	MessageReceive getById(Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(MessageReceive bean,Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(Long id);

	/**
	 * 根据MessageIdAndReceiverId查询
	*/
	MessageReceive getByMessageIdAndReceiverId(String messageId, Long receiverId);

	/**
	 * 根据MessageIdAndReceiverId更新
	*/
	Integer updateByMessageIdAndReceiverId(MessageReceive bean,String messageId, Long receiverId);

	/**
	 * 根据MessageIdAndReceiverId删除
	*/
	Integer deleteByMessageIdAndReceiverId(String messageId, Long receiverId);

	/**
	 * 将指定接收人的全部未读消息标记为已读
	*/
	Integer updateAllReadByReceiverId(Long receiverId, Date readTime);

	/**
	 * 按消息类型统计指定接收人的未读数
	*/
	List<Map<String, Object>> findUnreadCountGroupByType(Long receiverId);


}