package com.GJSMZ.patent.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 站内消息主表（sys_message）
 *
 * 说明：
 * - 一条消息 = 一份“消息内容/业务关联/扩展数据”
 * - 是否已读、是否已处理、是否删除 属于“用户态”，放在 sys_message_user 表
 * - 幂等依赖 idem_key 唯一索引，防止重复插入同一条业务消息
 */
@Data
@TableName(value = "sys_message", autoResultMap = true) // autoResultMap=true 才会启用 JSON typeHandler
public class SysMessage {

    /**
     * 消息主键（自增）
     */
    @TableId(value = "message_id", type = IdType.AUTO)
    private Long messageId;

    /**
     * 幂等键：业务方生成，防重复插入
     */
    private String idemKey;

    /**
     * 业务类型：APPROVAL / RENEW / PAYMENT 等
     * 用于前端根据 biz_type 做跳转、筛选、展示
     */
    private String bizType;

    /**
     * 业务ID：
     */
    private Long bizId;

    /**
     * 事件类型：
     * LEADER_TODO / ADMIN_TODO / FEE_CONFIRM / FEE_PAID / APP_SUBMIT_SUCCESS
     */
    private String eventType;

    /**
     * 消息标题（必填）
     */
    private String title;

    /**
     * 摘要内容（可为空）
     */
    private String content;

    /**
     * 跳转链接（前端路由/URL）
     */
    private String deepLink;

    /**
     * 扩展字段（JSON）：
     * 例如 ip_name / dept_name / deadline / renew_until / amount 等
     *
     * 使用 JacksonTypeHandler 将 MySQL JSON 映射为 Map
     * （也可以用 String 存 JSON 字符串，但 Map 对前端更友好）
     */
    @TableField(value = "payload", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> payload;

    /**
     * 发送人用户ID;0 表示系统自动发送
     */
    private Long senderId;

    /**
     * 优先级：1低 2普通 3高
     */
    private Integer priority;

    /**
     * 创建时间（DB 默认 CURRENT_TIMESTAMP）
     */
    private LocalDateTime createTime;

    /**
     * 过期时间（可选）
     * 如果你未来要支持“过期不展示/自动隐藏”，可用该字段
     */
    private LocalDateTime expireTime;
}

