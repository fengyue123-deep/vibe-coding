package com.smart.campus.service.impl;
import com.smart.campus.entity.po.MessageInfo;
import com.smart.campus.entity.query.MessageInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.MessageInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.MessageInfoMapper;
import java.util.List;

/**
 * @Description: 消息内容表
 * @author: FengYue
 * @date: 2026/12/25
 */
@Service("messageInfoService")
public class MessageInfoServiceImpl implements MessageInfoService {

	@Resource
	private MessageInfoMapper<MessageInfo,MessageInfoQuery> messageInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<MessageInfo> findListByParam(MessageInfoQuery query){
		return this.messageInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(MessageInfoQuery query){
		return this.messageInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<MessageInfo> findListByPage(MessageInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<MessageInfo> list = this.findListByParam(query);
		PaginationResultVo<MessageInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(MessageInfo bean){
		return this.messageInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<MessageInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.messageInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<MessageInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.messageInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据MessageId查询
	*/
	public MessageInfo getByMessageId(String messageId){
		return this.messageInfoMapper.selectByMessageId(messageId);
	}

	/**
	 * 根据MessageId更新
	*/
	public Integer updateByMessageId(MessageInfo bean, String messageId){
		return this.messageInfoMapper.updateByMessageId(bean, messageId);
	}

	/**
	 * 根据MessageId删除
	*/
	public Integer deleteByMessageId(String messageId){
		return this.messageInfoMapper.deleteByMessageId(messageId);
	}


}