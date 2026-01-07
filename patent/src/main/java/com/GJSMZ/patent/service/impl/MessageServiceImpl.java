package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.*;
import com.GJSMZ.patent.entity.SysMessage;
import com.GJSMZ.patent.entity.SysMessageUser;
import com.GJSMZ.patent.mapper.MessageQueryMapper;
import com.GJSMZ.patent.mapper.SysMessageMapper;
import com.GJSMZ.patent.mapper.SysMessageUserMapper;
import com.GJSMZ.patent.service.MessageService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final SysMessageMapper sysMessageMapper;
    private final SysMessageUserMapper sysMessageUserMapper;
    private final MessageQueryMapper messageQueryMapper;

    @Override
    public MessagePageResp page(MessageListQuery query) {
        Page<MessageVO> p = new Page<>(query.getPage(), query.getPageSize());
        var ipage = messageQueryMapper.pageInbox(p, query);
        return MessagePageResp.of(ipage.getTotal(), ipage.getRecords());
    }

    @Override
    public MessageSummaryDTO summary(Long receiverId) {
        MessageSummaryDTO dto = messageQueryMapper.summary(receiverId);
        if (dto == null) dto = new MessageSummaryDTO();
        return dto;
    }

    @Override
    public void markRead(Long receiverId, Long messageId) {
        LambdaUpdateWrapper<SysMessageUser> uw = new LambdaUpdateWrapper<SysMessageUser>()
                .eq(SysMessageUser::getReceiverId, receiverId)
                .eq(SysMessageUser::getMessageId, messageId)
                .eq(SysMessageUser::getIsDeleted, 0)
                .eq(SysMessageUser::getReadStatus, 0)
                .set(SysMessageUser::getReadStatus, 1)
                .set(SysMessageUser::getReadTime, LocalDateTime.now());
        sysMessageUserMapper.update(null, uw);
    }

    @Override
    public void markHandled(Long receiverId, Long messageId) {

        // 处理 = 必然已读：先尝试置已读（如果本来未读才会更新，不会覆盖 read_time）
        markRead(receiverId, messageId);

        LambdaUpdateWrapper<SysMessageUser> uw = new LambdaUpdateWrapper<SysMessageUser>()
                .eq(SysMessageUser::getReceiverId, receiverId)
                .eq(SysMessageUser::getMessageId, messageId)
                .eq(SysMessageUser::getIsDeleted, 0)
                .eq(SysMessageUser::getHandleStatus, 0)
                .set(SysMessageUser::getHandleStatus, 1)
                .set(SysMessageUser::getHandleTime, LocalDateTime.now());
        sysMessageUserMapper.update(null, uw);
    }

    @Override
    public void delete(Long receiverId, Long messageId) {
        LambdaUpdateWrapper<SysMessageUser> uw = new LambdaUpdateWrapper<SysMessageUser>()
                .eq(SysMessageUser::getReceiverId, receiverId)
                .eq(SysMessageUser::getMessageId, messageId)
                .eq(SysMessageUser::getIsDeleted, 0)
                .set(SysMessageUser::getIsDeleted, 1)
                .set(SysMessageUser::getDeleteTime, LocalDateTime.now());
        sysMessageUserMapper.update(null, uw);
    }

    /**
     * 通用发消息：幂等写 sys_message + 批量写 sys_message_user（insert ignore）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendCommon(SendMessageReq req) {
        if (req.getReceiverIds() == null || req.getReceiverIds().isEmpty()) {
            throw new IllegalArgumentException("receiverIds 不能为空");
        }

        Long messageId;

        // 1) 先写 sys_message（幂等）
        SysMessage existing = sysMessageMapper.selectByIdemKey(req.getIdemKey());
        if (existing != null) {
            messageId = existing.getMessageId();
        } else {
            SysMessage m = new SysMessage();
            m.setIdemKey(req.getIdemKey());
            m.setBizType(req.getBizType());
            m.setBizId(req.getBizId());
            m.setEventType(req.getEventType());
            m.setTitle(req.getTitle());
            m.setContent(req.getContent());
            m.setDeepLink(req.getDeepLink());
            m.setPayload(req.getPayload());
            m.setSenderId(req.getSenderId() == null ? 0L : req.getSenderId());
            m.setPriority(req.getPriority() == null ? 2 : req.getPriority());
            m.setCreateTime(LocalDateTime.now());

            try {
                sysMessageMapper.insert(m);
            } catch (DuplicateKeyException e) {
                // 并发时可能同时插入，转为查询
                SysMessage again = sysMessageMapper.selectByIdemKey(req.getIdemKey());
                if (again == null) throw e;
                m = again;
            }
            messageId = m.getMessageId();
        }

        // 2) 写 sys_message_user（insert ignore，避免重复）
        for (Long rid : req.getReceiverIds()) {
            SysMessageUser row = new SysMessageUser();
            row.setMessageId(messageId);
            row.setReceiverId(rid);
            sysMessageUserMapper.insertIgnore(row);
        }

        return messageId;
    }
}

