package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.MessageReceiveQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.MessageWebBiz;
import com.smart.campus.web.entity.dto.MessageReadWebDTO;
import com.smart.campus.web.entity.vo.MessageUnreadWebVO;
import com.smart.campus.web.entity.vo.MessageWebVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生端消息中心接口
 * 模块前缀 message：消息列表 / 未读统计 / 单条已读 / 全部已读。
 */
@RestController
@RequestMapping("/message")
@Validated
public class MessageController extends ABaseController {

    @Resource
    private MessageWebBiz messageWebBiz;

    /**
     * 当前学生的消息列表（支持按消息类型 / 阅读状态筛选，分页）
     */
    @GetMapping("loadMessageList")
    public ResponseVo<PaginationResultVo<MessageWebVO>> loadMessageList(MessageReceiveQuery query)
            throws BusinessException {
        return getSuccessResponseVo(messageWebBiz.loadMessageList(query));
    }

    /**
     * 当前学生的未读消息统计（总数 + 各类型未读数）
     */
    @GetMapping("getUnreadCount")
    public ResponseVo<MessageUnreadWebVO> getUnreadCount() throws BusinessException {
        return getSuccessResponseVo(messageWebBiz.getUnreadCount());
    }

    /**
     * 标记单条消息已读
     */
    @PostMapping("markRead")
    public ResponseVo<Void> markRead(@RequestBody @Valid MessageReadWebDTO dto) throws BusinessException {
        messageWebBiz.markRead(dto);
        return getSuccessResponseVo(null);
    }

    /**
     * 全部未读消息标记为已读
     */
    @PostMapping("markAllRead")
    public ResponseVo<Void> markAllRead() throws BusinessException {
        messageWebBiz.markAllRead();
        return getSuccessResponseVo(null);
    }
}
