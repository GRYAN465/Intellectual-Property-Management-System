package com.GJSMZ.patent.dto;

import lombok.Data;

import java.util.List;

/**
 * 分页返回对象
 */
@Data
public class MessagePageResp {
    private Long total;
    private List<MessageVO> list;

    public static MessagePageResp of(Long total, List<MessageVO> list) {
        MessagePageResp r = new MessagePageResp();
        r.total = total;
        r.list = list;
        return r;
    }
}

