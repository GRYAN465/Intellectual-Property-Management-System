package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.*;

public interface MessageService {

    MessagePageResp page(MessageListQuery query);

    MessageSummaryDTO summary(Long receiverId);

    void markRead(Long receiverId, Long messageId);

    void markHandled(Long receiverId, Long messageId);

    void delete(Long receiverId, Long messageId);

    /**
     * 通用发消息（供审批流程/Scheduler复用）
     * 要求 idemKey 幂等：重复请求不会插入第二条 sys_message
     */
    Long sendCommon(com.GJSMZ.patent.dto.SendMessageReq req);
}
