-- 删除已存在的表（如果存在）
DROP TABLE IF EXISTS `sys_message_user`;
DROP TABLE IF EXISTS `sys_message`;

-- 创建站内消息主表
CREATE TABLE `sys_message` (
                               `message_id`   BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息主键',
                               `idem_key`     VARCHAR(80) NOT NULL COMMENT '幂等键：业务方生成，防重复插入',
                               `biz_type`     VARCHAR(30) NOT NULL COMMENT '业务类型：APPROVAL/RENEW/PAYMENT等',
                               `biz_id`       BIGINT NOT NULL COMMENT '业务ID：如application_id / renew_id 等',
                               `event_type`   VARCHAR(50) NOT NULL COMMENT '事件类型：LEADER_TODO/ADMIN_TODO/FEE_CONFIRM/FEE_PAID等',
                               `title`        VARCHAR(200) NOT NULL COMMENT '标题',
                               `content`      VARCHAR(500) NULL COMMENT '摘要内容',
                               `deep_link`    VARCHAR(255) NULL COMMENT '跳转链接(前端路由/URL)',
                               `payload`      JSON NULL COMMENT '扩展字段：如ip_name/dept_name/deadline等',
                               `sender_id`    BIGINT NOT NULL DEFAULT 0 COMMENT '发送人：0表示系统',
                               `priority`     TINYINT NOT NULL DEFAULT 2 COMMENT '优先级：1低 2普通 3高',
                               `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               `expire_time`  DATETIME NULL COMMENT '过期时间(可选)',
                               PRIMARY KEY (`message_id`),
                               UNIQUE KEY `uk_sys_message_idem` (`idem_key`),
                               KEY `idx_sys_message_biz` (`biz_type`, `biz_id`),
                               KEY `idx_sys_message_event` (`event_type`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息主表';

-- 创建站内消息-接收人状态表
CREATE TABLE `sys_message_user` (
                                    `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
                                    `message_id`    BIGINT NOT NULL COMMENT '消息ID(sys_message.message_id)',
                                    `receiver_id`   BIGINT NOT NULL COMMENT '接收人用户ID(sys_user.user_id)',
                                    `read_status`   TINYINT NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
                                    `read_time`     DATETIME NULL COMMENT '已读时间',
                                    `handle_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未处理 1已处理(用于待办类消息)',
                                    `handle_time`   DATETIME NULL COMMENT '处理时间',
                                    `is_deleted`    TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除(软删)',
                                    `delete_time`   DATETIME NULL COMMENT '删除时间',
                                    PRIMARY KEY (`id`),
                                    UNIQUE KEY `uk_msg_receiver` (`message_id`, `receiver_id`),
                                    KEY `idx_receiver_read` (`receiver_id`, `read_status`, `id`),
                                    KEY `idx_receiver_handle` (`receiver_id`, `handle_status`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息-接收人状态表';