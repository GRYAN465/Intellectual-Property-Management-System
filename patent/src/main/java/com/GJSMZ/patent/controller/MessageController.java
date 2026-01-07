package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.*;
import com.GJSMZ.patent.service.MessageExternalNotifyService;
import com.GJSMZ.patent.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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
        if (req == null || req.getReceiverId() == null || req.getMessageId() == null) {
            return Resp.error(HttpStatus.QUERY_ERROR, "receiverId / messageId 不能为空");
        }
        messageService.markRead(req.getReceiverId(), req.getMessageId());
        return Resp.success(true);
    }

    /**
     * 标记已处理（待办）
     * POST /api/messages/handled
     * body: { "receiverId":1, "messageId":100 }
     *
     * 注意：你已在 Service 里实现 “handled = read + handled”
     */
    @PostMapping("/handled")
    public Resp<Boolean> markHandled(@RequestBody MessageActionReq req) {
        if (req == null || req.getReceiverId() == null || req.getMessageId() == null) {
            return Resp.error(HttpStatus.QUERY_ERROR, "receiverId / messageId 不能为空");
        }
        messageService.markHandled(req.getReceiverId(), req.getMessageId());
        return Resp.success(true);
    }

    /**
     * 删除（软删）
     * POST /api/messages/delete
     * body: { "receiverId":1, "messageId":100 }
     */
    @PostMapping("/delete")
    public Resp<Boolean> delete(@RequestBody MessageActionReq req) {
        if (req == null || req.getReceiverId() == null || req.getMessageId() == null) {
            return Resp.error(HttpStatus.QUERY_ERROR, "receiverId / messageId 不能为空");
        }
        messageService.delete(req.getReceiverId(), req.getMessageId());
        return Resp.success(true);
    }

    /**
     * 发送站内消息（写 sys_message + sys_message_user）
     * POST /api/messages/send
     *
     * body: SendMessageReq
     *
     * 你说 controller 不需要鉴权：那至少建议只在内网/网关白名单暴露
     */

    private final MessageExternalNotifyService externalNotifyService;

    @PostMapping("/send")
    public Resp<Long> send(@RequestBody SendMessageReq req) {
        if (req == null) {
            return Resp.error(HttpStatus.QUERY_ERROR, "请求体不能为空");
        }

        // 基础必填
        if (!StringUtils.hasText(req.getBizType())) {
            return Resp.error(HttpStatus.QUERY_ERROR, "bizType 不能为空");
        }
        if (req.getBizId() == null) {
            return Resp.error(HttpStatus.QUERY_ERROR, "bizId 不能为空");
        }
        if (!StringUtils.hasText(req.getEventType())) {
            return Resp.error(HttpStatus.QUERY_ERROR, "eventType 不能为空");
        }
        if (!StringUtils.hasText(req.getTitle())) {
            return Resp.error(HttpStatus.QUERY_ERROR, "title 不能为空");
        }
        if (req.getReceiverIds() == null || req.getReceiverIds().isEmpty()) {
            return Resp.error(HttpStatus.QUERY_ERROR, "receiverIds 不能为空");
        }

        // 非鉴权前提下的“最低限度防滥用”（可按需调整/删除）
        if (req.getReceiverIds().size() > 200) {
            return Resp.error(HttpStatus.QUERY_ERROR, "receiverIds 过多，最多 200");
        }
        if (req.getTitle().length() > 200) {
            return Resp.error(HttpStatus.QUERY_ERROR, "title 超长（最多200）");
        }
        if (req.getContent() != null && req.getContent().length() > 500) {
            return Resp.error(HttpStatus.QUERY_ERROR, "content 超长（最多500）");
        }

        // idemKey：强烈建议业务方必传以保证幂等。
        if (!StringUtils.hasText(req.getIdemKey())) {
            req.setIdemKey(req.getBizType() + ":" + req.getBizId() + ":" + req.getEventType() + ":" + UUID.randomUUID());
        }

        try {
            Long messageId = messageService.sendCommon(req);

            // 2) 入库成功后异步通知（有 phone 发短信，有 email 发邮件，都有就都发）
            //    异步内部会自己查 sys_user：selectBatchIds(receiverIds)
            externalNotifyService.notifyAsync(req);

            return Resp.success(messageId);
        } catch (IllegalArgumentException e) {
            return Resp.error(HttpStatus.QUERY_ERROR, e.getMessage());
        } catch (Exception e) {
            return Resp.error(HttpStatus.ERROR, "发送失败：" + e.getMessage());
        }
    }

}
