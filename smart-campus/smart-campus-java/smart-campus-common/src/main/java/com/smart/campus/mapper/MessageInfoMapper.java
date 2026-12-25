package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 消息内容表mapper
 * @author: FengYue
 * @date: 2026/12/25
 */
public interface MessageInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据MessageId查询
	*/
	T selectByMessageId(@Param("messageId")String messageId);

	/**
	 * 根据MessageId更新
	*/
	Integer updateByMessageId(@Param("bean")T t,@Param("messageId")String messageId);

	/**
	 * 根据MessageId删除
	*/
	Integer deleteByMessageId(@Param("messageId")String messageId);

}