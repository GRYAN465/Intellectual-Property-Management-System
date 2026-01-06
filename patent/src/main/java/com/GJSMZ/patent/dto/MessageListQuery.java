package com.GJSMZ.patent.dto;

import lombok.Data;

/**
 * 消息列表查询参数
 */
@Data
public class MessageListQuery {
    /** 接收人ID（开发期可从请求带，正式应从登录态取） */
    private Long receiverId;

    /** 页码：从 1 开始 */
    private Long page = 1L;

    /** 每页条数 */
    private Long pageSize = 10L;

    /** Tab: all / unread / todo */
    private String tab = "all";

    /** 事件类型筛选（可选） */
    private String eventType;

    /** 关键词（标题/摘要模糊搜索，可选） */
    private String keyword;
}

