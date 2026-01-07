package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.SysMessageUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysMessageUserMapper extends BaseMapper<SysMessageUser> {

    /**
     * INSERT IGNORE：避免 uk_msg_receiver(message_id, receiver_id) 重复
     */
    @Insert("""
        INSERT IGNORE INTO sys_message_user(message_id, receiver_id, read_status, handle_status, is_deleted)
        VALUES (#{messageId}, #{receiverId}, 0, 0, 0)
    """)
    int insertIgnore(SysMessageUser row);
}
