package com.GJSMZ.patent.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.GJSMZ.patent.dto.MessageListQuery;
import com.GJSMZ.patent.dto.MessageSummaryDTO;
import com.GJSMZ.patent.dto.MessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MessageQueryMapper {

    /**
     * 消息列表分页查询（sys_message_user + sys_message 联查）
     */
    IPage<MessageVO> pageInbox(Page<MessageVO> page, @Param("q") MessageListQuery q);

    /**
     * 顶部统计（未读、待办、已申请等）
     */
    MessageSummaryDTO summary(@Param("receiverId") Long receiverId);
}
