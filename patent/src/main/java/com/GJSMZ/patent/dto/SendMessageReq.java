package com.GJSMZ.patent.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 通用发消息请求（写 sys_message + sys_message_user）
 */
@Data
public class SendMessageReq {
    private String idemKey;
    private String bizType;
    private Long bizId;
    private String eventType;

    private String title;
    private String content;
    private String deepLink;
    private Map<String, Object> payload;

    private Long senderId = 0L;
    private Integer priority = 2;

    /** 接收人列表 */
    private List<Long> receiverIds;
}
