package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.SendMessageReq;
import com.GJSMZ.patent.service.MessageExternalNotifyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageAppService {

    private final MessageService messageService;
    private final MessageExternalNotifyService externalNotifyService;

    /** 入库成功后异步发邮箱/短信 */
    public Long sendAndNotify(SendMessageReq req) {
        Long messageId = messageService.sendCommon(req);
        externalNotifyService.notifyAsync(req); // 异步
        return messageId;
    }
}
