package com.GJSMZ.patent.dto;

import lombok.Data;

/**
 * 消息操作请求（已读/已处理/删除）
 */
@Data
public class MessageActionReq {
    private Long receiverId;
    private Long messageId;
}

