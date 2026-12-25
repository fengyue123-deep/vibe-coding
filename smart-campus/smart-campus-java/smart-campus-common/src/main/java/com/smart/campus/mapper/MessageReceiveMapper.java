package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;
/**
 * @Description: 消息接收表mapper
 * @author: FengYue
 * @date: 2026/12/25
 */
public interface MessageReceiveMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据Id查询
	*/
	T selectById(@Param("id")Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(@Param("bean")T t,@Param("id")Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(@Param("id")Long id);

	/**
	 * 根据MessageIdAndReceiverId查询
	*/
	T selectByMessageIdAndReceiverId(@Param("messageId")String messageId, @Param("receiverId")Long receiverId);

	/**
	 * 根据MessageIdAndReceiverId更新
	*/
	Integer updateByMessageIdAndReceiverId(@Param("bean")T t,@Param("messageId")String messageId, @Param("receiverId")Long receiverId);

	/**
	 * 根据MessageIdAndReceiverId删除
	*/
	Integer deleteByMessageIdAndReceiverId(@Param("messageId")String messageId, @Param("receiverId")Long receiverId);

	/**
	 * 将指定接收人的全部未读消息标记为已读
	*/
	Integer updateAllReadByReceiverId(@Param("receiverId")Long receiverId, @Param("readTime")Date readTime);

	/**
	 * 按消息类型统计指定接收人的未读数
	*/
	List<Map<String, Object>> selectUnreadCountGroupByType(@Param("receiverId")Long receiverId);

}