package com.GJSMZ.patent.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 消息列表展示对象（sys_message + sys_message_user 联查）
 */
@Data
public class MessageVO {
    private Long messageId;

    private String bizType;
    private Long bizId;
    private String eventType;

    private String title;
    private String content;
    private String deepLink;
    private Map<String, Object> payload;

    private LocalDateTime createTime;

    /** 0未读 1已读 */
    private Integer readStatus;

    /** 0未处理 1已处理 */
    private Integer handleStatus;
}
