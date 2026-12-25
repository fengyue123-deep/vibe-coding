package com.smart.campus.service;

import java.util.List;

/**
 * 站内消息发送服务
 * 业务方在业务动作完成后调用，由本服务统一落库消息主表并按接收人批量写入消息接收表。
 * 管理端（公告 / 考试 / 批阅 / 课程）与用户端（自动批阅提交）共用。
 */
public interface MessageSendService {

	/**
	 * 发送一条站内消息
	 *
	 * @param messageType 消息类型（见 MessageTypeEnum）
	 * @param title       消息标题
	 * @param content     消息内容
	 * @param bizId       关联业务ID（含义随 messageType）
	 * @param courseId    关联课程ID（可为空）
	 * @param senderId    发送人ID（可为空）
	 * @param receiverIds 接收人ID集合（去重后批量写入）
	 */
	void sendMessage(Integer messageType, String title, String content, String bizId, String courseId,
			Long senderId, List<Long> receiverIds);
}
