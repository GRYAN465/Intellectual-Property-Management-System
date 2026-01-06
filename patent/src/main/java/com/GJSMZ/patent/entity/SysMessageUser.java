package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站内消息-接收人状态表（sys_message_user）
 *
 * 说明：
 * - 一条 sys_message 可对应多个接收人（多对多的一端实现）
 * - read_status/handle_status/is_deleted 都是“用户态”，每个用户独立
 * - 唯一约束 uk_msg_receiver(message_id, receiver_id) 防止同一用户重复关联
 */
@Data
@TableName("sys_message_user")
public class SysMessageUser {

    /**
     * 主键（自增）
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 消息ID（sys_message.message_id）
     */
    private Long messageId;

    /**
     * 接收人用户ID（sys_user.user_id）
     */
    private Long receiverId;

    /**
     * 是否已读：0未读 1已读
     */
    private Integer readStatus;

    /**
     * 已读时间（read_status=1 时写入）
     */
    private LocalDateTime readTime;

    /**
     * 是否已处理（待办类消息使用）：0未处理 1已处理
     * - LEADER_TODO / ADMIN_TODO / FEE_CONFIRM 属于待办
     * - 其他消息一般不需要处理，可保持 0
     */
    private Integer handleStatus;

    /**
     * 处理时间（handle_status=1 时写入）
     */
    private LocalDateTime handleTime;

    /**
     * 是否删除（软删）：0正常 1删除
     * 只影响当前 receiverId 的消息列表显示，不影响其他接收人
     */
    private Integer isDeleted;

    /**
     * 删除时间（is_deleted=1 时写入）
     */
    private LocalDateTime deleteTime;
}

