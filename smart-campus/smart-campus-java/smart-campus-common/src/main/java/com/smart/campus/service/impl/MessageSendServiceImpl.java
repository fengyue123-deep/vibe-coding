package com.smart.campus.service.impl;

import com.smart.campus.entity.po.MessageInfo;
import com.smart.campus.entity.po.MessageReceive;
import com.smart.campus.service.MessageInfoService;
import com.smart.campus.service.MessageReceiveService;
import com.smart.campus.service.MessageSendService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 站内消息发送服务实现
 * 消息主表写 1 条，接收表按接收人去重后分批批量写入，避免单次 SQL 过大。
 */
@Service("messageSendService")
public class MessageSendServiceImpl implements MessageSendService {

	/**
	 * 接收人批量写入分片大小
	 */
	private static final int RECEIVER_BATCH_SIZE = 500;

	@Resource
	private MessageInfoService messageInfoService;

	@Resource
	private MessageReceiveService messageReceiveService;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void sendMessage(Integer messageType, String title, String content, String bizId, String courseId,
			Long senderId, List<Long> receiverIds) {
		if (messageType == null || !StringUtils.hasText(title)) {
			return;
		}
		if (receiverIds == null || receiverIds.isEmpty()) {
			return;
		}
		List<Long> distinctIds = receiverIds.stream()
				.filter(Objects::nonNull)
				.distinct()
				.collect(Collectors.toList());
		if (distinctIds.isEmpty()) {
			return;
		}

		Date now = new Date();
		String messageId = UUID.randomUUID().toString().replace("-", "");

		MessageInfo info = new MessageInfo();
		info.setMessageId(messageId);
		info.setMessageType(messageType);
		info.setTitle(title);
		info.setContent(content);
		info.setBizId(bizId);
		info.setCourseId(courseId);
		info.setSenderId(senderId);
		info.setCreateTime(now);
		info.setUpdateTime(now);
		messageInfoService.add(info);

		for (int i = 0; i < distinctIds.size(); i += RECEIVER_BATCH_SIZE) {
			List<Long> chunk = distinctIds.subList(i, Math.min(i + RECEIVER_BATCH_SIZE, distinctIds.size()));
			List<MessageReceive> receiveList = new ArrayList<>(chunk.size());
			for (Long receiverId : chunk) {
				MessageReceive receive = new MessageReceive();
				receive.setMessageId(messageId);
				receive.setReceiverId(receiverId);
				receive.setMessageType(messageType);
				receive.setReadStatus(0);
				receive.setCreateTime(now);
				receive.setUpdateTime(now);
				receiveList.add(receive);
			}
			messageReceiveService.addBatch(receiveList);
		}
	}
}
