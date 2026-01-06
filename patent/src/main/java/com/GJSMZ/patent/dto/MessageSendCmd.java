package com.GJSMZ.patent.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class MessageSendCmd {

    private String idemKey;

    private String bizType;
    private Long bizId;

    private String eventType;

    private String title;
    private String content;
    private String deepLink;
    private Map<String, Object> payload;

    private Long senderId = 0L;      // 默认系统
    private Integer priority = 2;    // 默认普通
    private LocalDateTime expireTime;

    private List<Long> receiverIds;  // 必填：一个或多个接收人
}

