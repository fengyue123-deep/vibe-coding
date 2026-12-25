package com.smart.campus.service.impl;
import com.smart.campus.entity.po.MessageReceive;
import com.smart.campus.entity.query.MessageReceiveQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.MessageReceiveService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.MessageReceiveMapper;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 消息接收表
 * @author: FengYue
 * @date: 2026/12/25
 */
@Service("messageReceiveService")
public class MessageReceiveServiceImpl implements MessageReceiveService {

	@Resource
	private MessageReceiveMapper<MessageReceive,MessageReceiveQuery> messageReceiveMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<MessageReceive> findListByParam(MessageReceiveQuery query){
		return this.messageReceiveMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(MessageReceiveQuery query){
		return this.messageReceiveMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<MessageReceive> findListByPage(MessageReceiveQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<MessageReceive> list = this.findListByParam(query);
		PaginationResultVo<MessageReceive> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(MessageReceive bean){
		return this.messageReceiveMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<MessageReceive> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.messageReceiveMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<MessageReceive> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.messageReceiveMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public MessageReceive getById(Long id){
		return this.messageReceiveMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(MessageReceive bean, Long id){
		return this.messageReceiveMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.messageReceiveMapper.deleteById(id);
	}

	/**
	 * 根据MessageIdAndReceiverId查询
	*/
	public MessageReceive getByMessageIdAndReceiverId(String messageId, Long receiverId){
		return this.messageReceiveMapper.selectByMessageIdAndReceiverId(messageId, receiverId);
	}

	/**
	 * 根据MessageIdAndReceiverId更新
	*/
	public Integer updateByMessageIdAndReceiverId(MessageReceive bean, String messageId, Long receiverId){
		return this.messageReceiveMapper.updateByMessageIdAndReceiverId(bean, messageId, receiverId);
	}

	/**
	 * 根据MessageIdAndReceiverId删除
	*/
	public Integer deleteByMessageIdAndReceiverId(String messageId, Long receiverId){
		return this.messageReceiveMapper.deleteByMessageIdAndReceiverId(messageId, receiverId);
	}

	/**
	 * 将指定接收人的全部未读消息标记为已读
	*/
	public Integer updateAllReadByReceiverId(Long receiverId, Date readTime){
		if (receiverId == null){
			return 0;
		}
		return this.messageReceiveMapper.updateAllReadByReceiverId(receiverId, readTime);
	}

	/**
	 * 按消息类型统计指定接收人的未读数
	*/
	public List<Map<String, Object>> findUnreadCountGroupByType(Long receiverId){
		if (receiverId == null){
			return new ArrayList<>();
		}
		return this.messageReceiveMapper.selectUnreadCountGroupByType(receiverId);
	}


}