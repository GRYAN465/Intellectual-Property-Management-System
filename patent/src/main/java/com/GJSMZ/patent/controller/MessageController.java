package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.Resp;
import com.GJSMZ.patent.dto.*;
import com.GJSMZ.patent.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 消息列表（分页+筛选）
     * GET /api/messages?receiverId=1&page=1&pageSize=10&tab=all&eventType=&keyword=
     */
    @GetMapping
    public Resp<MessagePageResp> page(MessageListQuery query) {
        return Resp.success(messageService.page(query));
    }

    /**
     * 统计（顶部卡片、未读数）
     * GET /api/messages/summary?receiverId=1
     */
    @GetMapping("/summary")
    public Resp<MessageSummaryDTO> summary(@RequestParam Long receiverId) {
        return Resp.success(messageService.summary(receiverId));
    }

    /**
     * 标记已读
     * POST /api/messages/read
     * body: { "receiverId":1, "messageId":100 }
     */
    @PostMapping("/read")
    public Resp<Boolean> markRead(@RequestBody MessageActionReq req) {
        messageService.markRead(req.getReceiverId(), req.getMessageId());
        return Resp.success(true);
    }

    /**
     * 标记已处理（待办）
     * POST /api/messages/handled
     */
    @PostMapping("/handled")
    public Resp<Boolean> markHandled(@RequestBody MessageActionReq req) {
        messageService.markHandled(req.getReceiverId(), req.getMessageId());
        return Resp.success(true);
    }

    /**
     * 删除（软删）
     * POST /api/messages/delete
     */
    @PostMapping("/delete")
    public Resp<Boolean> delete(@RequestBody MessageActionReq req) {
        messageService.delete(req.getReceiverId(), req.getMessageId());
        return Resp.success(true);
    }
}
