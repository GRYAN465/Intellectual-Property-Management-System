package com.GJSMZ.patent.dto;

import lombok.Data;

/**
 * 消息统计（用于顶部卡片/未读数）
 */
@Data
public class MessageSummaryDTO {
    private Integer leaderTodo;
    private Integer adminTodo;
    private Integer rejected;
    private Integer feeConfirm;
    private Integer feePaid;
    private Integer submitted;
    private Integer unreadTotal;
}

