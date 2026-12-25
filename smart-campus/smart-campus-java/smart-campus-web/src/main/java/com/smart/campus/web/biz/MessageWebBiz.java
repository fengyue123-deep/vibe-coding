package com.smart.campus.web.biz;

import com.smart.campus.entity.po.MessageInfo;
import com.smart.campus.entity.po.MessageReceive;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.MessageInfoQuery;
import com.smart.campus.entity.query.MessageReceiveQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.MessageInfoService;
import com.smart.campus.service.MessageReceiveService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.DateUtils;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.MessageReadWebDTO;
import com.smart.campus.web.entity.vo.MessageTypeUnreadWebVO;
import com.smart.campus.web.entity.vo.MessageUnreadWebVO;
import com.smart.campus.web.entity.vo.MessageWebVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学生端消息中心业务编排
 * 消息按接收人隔离：接收表主查询强制 receiver_id = 当前登录学生，
 * 标题 / 内容 / 发送人 / 批阅业务关联按当前页 message_id 批量补全，避免 N+1。
 */
@Service
public class MessageWebBiz {

    /**
     * 消息类型范围：1课程通知 ~ 5公告消息
     */
    private static final int MESSAGE_TYPE_MIN = 1;
    private static final int MESSAGE_TYPE_MAX = 5;

    /**
     * 阅读状态：未读 / 已读
     */
    private static final int READ_STATUS_UNREAD = 0;
    private static final int READ_STATUS_READ = 1;

    /**
     * 批阅类消息类型
     */
    private static final int MESSAGE_TYPE_HOMEWORK_GRADE = MessageTypeEnum.HOMEWORK_GRADE.getType();
    private static final int MESSAGE_TYPE_EXAM_GRADE = MessageTypeEnum.EXAM_GRADE.getType();

    @Resource
    private MessageReceiveService messageReceiveService;

    @Resource
    private MessageInfoService messageInfoService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private PaperSubmitService paperSubmitService;

    /**
     * 分页查询当前学生的消息列表
     */
    public PaginationResultVo<MessageWebVO> loadMessageList(MessageReceiveQuery query) throws BusinessException {
        Long userId = requireUserId();

        // 仅采信类型 / 阅读状态 / 分页参数，接收人与排序由后端强制指定，避免越权与排序注入
        MessageReceiveQuery safeQuery = new MessageReceiveQuery();
        safeQuery.setReceiverId(userId);
        safeQuery.setPageNo(query == null ? null : query.getPageNo());
        safeQuery.setPageSize(query == null ? null : query.getPageSize());
        if (query != null) {
            Integer messageType = query.getMessageType();
            if (messageType != null && messageType >= MESSAGE_TYPE_MIN && messageType <= MESSAGE_TYPE_MAX) {
                safeQuery.setMessageType(messageType);
            }
            Integer readStatus = query.getReadStatus();
            if (readStatus != null && (readStatus == READ_STATUS_UNREAD || readStatus == READ_STATUS_READ)) {
                safeQuery.setReadStatus(readStatus);
            }
        }
        safeQuery.setOrderBy("create_time desc, id desc");

        PaginationResultVo<MessageReceive> page = messageReceiveService.findListByPage(safeQuery);
        List<MessageReceive> receives = page.getList();
        if (receives.isEmpty()) {
            return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                    page.getPageTotal(), new ArrayList<>());
        }

        List<String> messageIds = receives.stream()
                .map(MessageReceive::getMessageId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        Map<String, MessageInfo> infoMap = new HashMap<>();
        if (!messageIds.isEmpty()) {
            MessageInfoQuery infoQuery = new MessageInfoQuery();
            infoQuery.setMessageIds(messageIds);
            for (MessageInfo info : messageInfoService.findListByParam(infoQuery)) {
                infoMap.put(info.getMessageId(), info);
            }
        }

        Set<Long> senderIds = infoMap.values().stream()
                .map(MessageInfo::getSenderId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> senderNameMap = new HashMap<>();
        if (!senderIds.isEmpty()) {
            for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(senderIds))) {
                senderNameMap.put(user.getUserId(), user.getRealName());
            }
        }

        // 批阅类消息 bizId 为提交ID，批量解析对应考试ID / 课时资源ID 供前端跳转
        List<String> gradeSubmitIds = infoMap.values().stream()
                .filter(info -> info.getMessageType() != null
                        && (info.getMessageType() == MESSAGE_TYPE_HOMEWORK_GRADE
                        || info.getMessageType() == MESSAGE_TYPE_EXAM_GRADE))
                .map(MessageInfo::getBizId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        Map<String, PaperSubmit> submitMap = new HashMap<>();
        if (!gradeSubmitIds.isEmpty()) {
            for (PaperSubmit submit : paperSubmitService.findListBySubmitIds(gradeSubmitIds)) {
                submitMap.put(submit.getSubmitId(), submit);
            }
        }

        List<MessageWebVO> voList = new ArrayList<>(receives.size());
        for (MessageReceive receive : receives) {
            MessageWebVO vo = new MessageWebVO();
            vo.setId(receive.getId());
            vo.setMessageId(receive.getMessageId());
            vo.setMessageType(receive.getMessageType());
            vo.setReadStatus(receive.getReadStatus());
            vo.setReadTime(formatDate(receive.getReadTime()));
            vo.setCreateTime(formatDate(receive.getCreateTime()));

            MessageInfo info = infoMap.get(receive.getMessageId());
            if (info != null) {
                vo.setTitle(info.getTitle());
                vo.setContent(info.getContent());
                vo.setBizId(info.getBizId());
                vo.setCourseId(info.getCourseId());
                vo.setSenderId(info.getSenderId());
                vo.setSenderName(senderNameMap.get(info.getSenderId()));
                if (info.getMessageType() != null && info.getMessageType() == MESSAGE_TYPE_HOMEWORK_GRADE) {
                    PaperSubmit submit = submitMap.get(info.getBizId());
                    if (submit != null) {
                        if (StringUtils.hasText(submit.getCourseResourceId())) {
                            vo.setCourseResourceId(submit.getCourseResourceId());
                        }
                        if (!StringUtils.hasText(vo.getCourseId())) {
                            vo.setCourseId(submit.getCourseId());
                        }
                    }
                } else if (info.getMessageType() != null && info.getMessageType() == MESSAGE_TYPE_EXAM_GRADE) {
                    PaperSubmit submit = submitMap.get(info.getBizId());
                    if (submit != null) {
                        if (StringUtils.hasText(submit.getExamId())) {
                            vo.setExamId(submit.getExamId());
                        }
                        if (!StringUtils.hasText(vo.getCourseId())) {
                            vo.setCourseId(submit.getCourseId());
                        }
                    }
                }
            } else {
                vo.setTitle("系统消息");
                vo.setContent("");
            }
            voList.add(vo);
        }
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                page.getPageTotal(), voList);
    }

    /**
     * 当前学生未读消息统计（总数 + 各类型未读数）
     */
    public MessageUnreadWebVO getUnreadCount() throws BusinessException {
        Long userId = requireUserId();
        List<MessageTypeUnreadWebVO> types = new ArrayList<>();
        int totalCount = 0;
        for (Map<String, Object> row : messageReceiveService.findUnreadCountGroupByType(userId)) {
            Object typeObj = row.get("messageType");
            Object totalObj = row.get("total");
            if (!(typeObj instanceof Number) || !(totalObj instanceof Number)) {
                continue;
            }
            MessageTypeUnreadWebVO item = new MessageTypeUnreadWebVO();
            item.setMessageType(((Number) typeObj).intValue());
            item.setCount(((Number) totalObj).intValue());
            totalCount += item.getCount();
            types.add(item);
        }
        types.sort(Comparator.comparing(MessageTypeUnreadWebVO::getMessageType,
                Comparator.nullsLast(Comparator.naturalOrder())));

        MessageUnreadWebVO vo = new MessageUnreadWebVO();
        vo.setTotalCount(totalCount);
        vo.setTypes(types);
        return vo;
    }

    /**
     * 标记单条消息已读（仅限当前接收人，已读则幂等返回）
     */
    public void markRead(MessageReadWebDTO dto) throws BusinessException {
        Long userId = requireUserId();
        if (dto == null || !StringUtils.hasText(dto.getMessageId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "消息ID不能为空");
        }
        String messageId = dto.getMessageId().trim();
        MessageReceive exist = messageReceiveService.getByMessageIdAndReceiverId(messageId, userId);
        if (exist == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "消息不存在");
        }
        if (Integer.valueOf(READ_STATUS_READ).equals(exist.getReadStatus())) {
            return;
        }
        Date now = new Date();
        MessageReceive update = new MessageReceive();
        update.setReadStatus(READ_STATUS_READ);
        update.setReadTime(now);
        update.setUpdateTime(now);
        messageReceiveService.updateByMessageIdAndReceiverId(update, messageId, userId);
    }

    /**
     * 当前学生全部未读消息标记为已读
     */
    public void markAllRead() throws BusinessException {
        Long userId = requireUserId();
        messageReceiveService.updateAllReadByReceiverId(userId, new Date());
    }

    private Long requireUserId() throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "登录已失效，请重新登录");
        }
        return userId;
    }

    private String formatDate(Date date) {
        return date == null ? null : DateUtils.format(date, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern());
    }
}
