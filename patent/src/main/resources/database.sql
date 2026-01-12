-- 建议：MySQL 8.x / MariaDB 10.x
-- 不建外键；只保留主键/唯一约束/索引
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `ip_change`;
DROP TABLE IF EXISTS `sys_operation_log`;
DROP TABLE IF EXISTS `ip_renew_record`;
DROP TABLE IF EXISTS `ip_document`;
DROP TABLE IF EXISTS `ip_copyright`;
DROP TABLE IF EXISTS `ip_trademark`;
DROP TABLE IF EXISTS `ip_patent`;
DROP TABLE IF EXISTS `ip_approval_process`;
DROP TABLE IF EXISTS `ip_application_submit`;
DROP TABLE IF EXISTS `dept_user_relation`;
DROP TABLE IF EXISTS `sys_dept`;
DROP TABLE IF EXISTS `sys_verify_code`;
DROP TABLE IF EXISTS `sys_user`;

-- 用户信息表（sys_user）
CREATE TABLE `sys_user` (
                            `user_id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一主键',
                            `user_name`    VARCHAR(50)  NULL COMMENT '用户名（登录账号）',
                            `real_name`    VARCHAR(20)  NOT NULL COMMENT '真实姓名',
                            `password`     VARCHAR(100) NOT NULL COMMENT '加密密码',
                            `phone`        VARCHAR(11)  NULL COMMENT '手机号码',
                            `email`        VARCHAR(50)  NULL COMMENT '邮箱',
                            `status`       TINYINT      NOT NULL COMMENT '用户状态：0-禁用，1-正常',
                            `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `update_time`  DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            `role_code`    TINYINT      NULL COMMENT '权限：0非管理 1管理 2组长',

    -- 文档仅出现“性别/职位”字样但未给出字段名/类型，这里按常见设计补充，可按需删除
                            `gender`       TINYINT      NULL COMMENT '性别',
                            `position`     VARCHAR(50)  NULL COMMENT '职位',

                            PRIMARY KEY (`user_id`),
                            KEY `idx_sys_user_status` (`status`),
                            KEY `idx_sys_user_phone` (`phone`),
                            KEY `idx_sys_user_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 部门 / 团队表（sys_dept）
CREATE TABLE `sys_dept` (
                            `dept_id`     BIGINT      NOT NULL AUTO_INCREMENT COMMENT '部门唯一主键',
                            `dept_name`   VARCHAR(50) NOT NULL COMMENT '部门/团队名称',
                            `leader_id`   BIGINT      NOT NULL COMMENT '部门负责人用户ID',
                            `status`      TINYINT     NOT NULL COMMENT '部门状态：0-禁用，1-正常',
                            `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `dept_num`    INT         NOT NULL COMMENT '部门人数',
                            PRIMARY KEY (`dept_id`),
                            KEY `idx_sys_dept_leader` (`leader_id`),
                            KEY `idx_sys_dept_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门/团队表';

-- 部门-用户关联表（dept_user_relation）
CREATE TABLE `dept_user_relation` (
                                      `relation_id` BIGINT   NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
                                      `dept_id`     BIGINT   NOT NULL COMMENT '关联部门ID',
                                      `user_id`     BIGINT   NOT NULL COMMENT '关联用户ID',
                                      `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                      PRIMARY KEY (`relation_id`),
                                      KEY `idx_dept_user_relation_dept` (`dept_id`),
                                      KEY `idx_dept_user_relation_user` (`user_id`),
                                      UNIQUE KEY `uk_dept_user` (`dept_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门-用户关联表';

-- 验证码表（sys_verify_code）
CREATE TABLE `sys_verify_code` (
                                   `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID（主键）',
                                   `target`      VARCHAR(50) NOT NULL COMMENT '手机号/邮箱',
                                   `code`        VARCHAR(6)  NOT NULL COMMENT '验证码',
                                   `type`        TINYINT     NOT NULL COMMENT '类型：1-注册，2-找回密码',
                                   `expire_time` DATETIME    NOT NULL COMMENT '过期时间',
                                   `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   PRIMARY KEY (`id`),
                                   KEY `idx_target_type` (`target`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';

-- 知识产权申请提交表（ip_application_submit）
CREATE TABLE `ip_application_submit` (
                                         `application_id` BIGINT       NOT NULL AUTO_INCREMENT COMMENT '申请ID',
                                         `ip_type`        TINYINT      NOT NULL COMMENT '知识产权类型：1-专利，2-商标，3-著作权',
                                         `ip_name`        VARCHAR(100) NOT NULL COMMENT '知识产权名称',
                                         `applicant_id`   BIGINT       NOT NULL COMMENT '申请人ID（sys_user.user_id）',
                                         `apply_dept_id`  BIGINT       NOT NULL COMMENT '申请部门ID（sys_dept.dept_id）',
                                         `apply_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
                                         `current_step`   TINYINT      NOT NULL DEFAULT 1 COMMENT '当前步骤：0-草稿 1-申请，2-组长审批，3-管理员审批，4-已入库 5-驳回 ',
                                         `reject_step`   TINYINT      NULL  COMMENT '2-组长审批，3-管理员审批',
                                         `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                         `update_time`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                         PRIMARY KEY (`application_id`),
                                         KEY `idx_ip_applicant` (`applicant_id`),
                                         KEY `idx_ip_apply_dept` (`apply_dept_id`),
                                         KEY `idx_ip_type_status_step` (`ip_type`, `current_step`),
                                         KEY `idx_ip_apply_time` (`apply_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权申请提交表';

-- 审批流程记录表（ip_approval_process）
CREATE TABLE `ip_approval_process` (
                                       `process_id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '流程ID',
                                       `application_id`     BIGINT      NOT NULL COMMENT '关联申请ID（ip_application_submit.application_id）',
                                       `approver_role_code` TINYINT NOT NULL COMMENT '审批人角色编码：012，根据角色表',
                                       `approver_name`    VARCHAR(50)  NULL COMMENT '审批人用户名',
                                       `approver_id`        BIGINT      NOT NULL COMMENT '审批人用户ID（sys_user.user_id）',
                                       `approval_action`    TINYINT     NOT NULL COMMENT '审批动作：1-通过，2-驳回',
                                       `approval_opinion`   VARCHAR(200) NULL COMMENT '审批意见',
                                       `approval_time`      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
                                       PRIMARY KEY (`process_id`),
                                       KEY `idx_approval_app` (`application_id`),
                                       KEY `idx_approval_approver` (`approver_id`),
                                       KEY `idx_approval_time` (`approval_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程记录表';

-- 专利表（ip_patent）
CREATE TABLE `ip_patent` (
                             `application_id`      BIGINT       NOT NULL COMMENT '关联申请ID（主键）',
                             `ip_name`             VARCHAR(100)  NOT NULL COMMENT '知识产权名称',
                             `patent_type`    TINYINT       NOT NULL COMMENT '专利类型：1-发明专利 2-实用新型 3-外观设计 */',
                             `application_number`  VARCHAR(100)  NOT NULL COMMENT '申请号',
                             `publication_number`  VARCHAR(50)   NULL COMMENT '公开号',
                             `publication_date`    DATE          NULL COMMENT '公开日',
                             `expire_date`    DATE          NULL COMMENT '到期日',
                             `classification_code` VARCHAR(50)   NULL COMMENT '专利分类号（IPC）',
                             `certificate_number`  VARCHAR(50)   NULL COMMENT '专利证书号',
                             `country_region`      CHAR(2)       NOT NULL DEFAULT 'CN' COMMENT '国别/地区',
                             `legal_status`        VARCHAR(20)   NULL COMMENT '法律状态',
                             `annual_fee_amount`   DECIMAL(10,2) NULL COMMENT '上次缴费金额',
                             `create_time`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             `agency_state`        TINYINT       NOT NULL COMMENT '代理状态：1正常 2未过期待缴费 3过期',
                             `preview_status`      TINYINT       NOT NULL COMMENT '知识产权状态：1私密 2组员可查看 3公开',
                             `application_fee`     DECIMAL(10,2) NULL COMMENT '申请费',
                             `remark`             VARCHAR(100)  NOT NULL COMMENT '备注',
                             PRIMARY KEY (`application_id`),
                             UNIQUE KEY `uk_patent_certificate_number` (`certificate_number`),
                             KEY `idx_patent_application_number` (`application_number`),
                             KEY `idx_patent_status` (`agency_state`, `preview_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专利表';

-- 商标表（ip_trademark）
CREATE TABLE `ip_trademark` (
                                `application_id`        BIGINT       NOT NULL COMMENT '关联申请ID（主键）',
                                `trademark_no`          VARCHAR(50)   NOT NULL COMMENT '商标注册号（官方唯一编号）',
                                `ip_name`               VARCHAR(100)  NOT NULL COMMENT '知识产权名称',
                                `agent_name`            VARCHAR(50)   NULL COMMENT '代理人姓名',
                                `application_fee`       DECIMAL(10,2) NULL COMMENT '申请费',
                                `approval_reg_date`     DATE          NOT NULL COMMENT '核准注册日',
                                `expire_date`           DATE          NOT NULL COMMENT '到期日',
                                `legal_validity_period` INT           NOT NULL DEFAULT 10 COMMENT '法定有效期（年）',
                                `right_subject`         VARCHAR(200)  NULL COMMENT '权利主体（商标权人）',
                                `agency_state`          TINYINT       NOT NULL COMMENT '代理状态：1正常 2未过期待缴费 3过期',
                                `preview_status`        TINYINT       NOT NULL COMMENT '知识产权状态：1私密 2组员可查看 3公开',
                                `annual_fee_amount`     DECIMAL(10,2) NULL COMMENT '上次缴费金额',
                                `agency_name`           VARCHAR(100)  NULL COMMENT '代理机构名称',
                                `create_time`           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `update_time`           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `remark`             VARCHAR(100)  NOT NULL COMMENT '备注',
                                PRIMARY KEY (`application_id`),
                                UNIQUE KEY `uk_trademark_no` (`trademark_no`),
                                KEY `idx_trademark_expire` (`expire_date`),
                                KEY `idx_trademark_status` (`agency_state`, `preview_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商标表';

-- 著作权表（ip_copyright）
CREATE TABLE `ip_copyright` (
                                `application_id`     BIGINT       NOT NULL COMMENT '关联申请ID（主键）',
                                `ip_name`            VARCHAR(100)  NOT NULL COMMENT '知识产权名称',
                                `work_type`          TINYINT       NOT NULL COMMENT '作品类型：1-文字，2-口述，…14-软件',
                                `authors`            TEXT          NULL COMMENT '作者列表（JSON）',
                                `author_count`       INT           NOT NULL DEFAULT 1 COMMENT '作者数量',
                                `first_author`       VARCHAR(50)   NULL COMMENT '第一作者',
                                `copyright_owner`    VARCHAR(200)  NULL COMMENT '著作权人（权利主体）',
                                `owner_type`         TINYINT       NULL COMMENT '权利人类型：1自然人 2法人 3其他组织',
                                `protection_period`  INT           NULL COMMENT '保护期限（年）',
                                `agency_name`        VARCHAR(100)  NULL COMMENT '代理机构名称',
                                `agent_name`         VARCHAR(50)   NULL COMMENT '代理人姓名',
                                `registration_fee`   DECIMAL(10,2) NULL COMMENT '登记费',
                                `publish_date`       DATE          NOT NULL COMMENT '发表日',
                                `expire_date`        DATE          NOT NULL COMMENT '到期日',
                                `copyright_state`    TINYINT       NOT NULL COMMENT '状态：1正常 2过期',
                                `preview_status`     TINYINT       NOT NULL COMMENT '知识产权状态：1私密 2组员可查看 3公开',
                                `create_time`        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `update_time`        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `remark`             VARCHAR(100)  NOT NULL COMMENT '备注',
                                PRIMARY KEY (`application_id`),
                                KEY `idx_copyright_expire` (`expire_date`),
                                KEY `idx_copyright_status` (`copyright_state`, `preview_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='著作权表';

-- 知识产权文档表（ip_document）
CREATE TABLE `ip_document` (
                               `doc_id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '文档唯一主键',
                               `ip_id`          BIGINT       NOT NULL COMMENT '关联知识产权ID（application_id）',
                               `doc_name`       VARCHAR(100) NOT NULL COMMENT '文档名称',
                               `doc_type`       VARCHAR(20)  NOT NULL COMMENT '文档格式',
                               `doc_size`       BIGINT       NOT NULL COMMENT '文档大小（字节）',
                               `doc_url`        VARCHAR(255) NOT NULL COMMENT '文档存储路径/访问地址',
                               `upload_user_id` BIGINT       NOT NULL COMMENT '上传人用户ID',
                               `ip_state`       TINYINT      NOT NULL COMMENT 'IP状态：1正常 2未过期待缴费 3过期',
                               `preview_status` TINYINT      NULL COMMENT '预览状态：1不支持 2组员可预览 3公开预览',
                               PRIMARY KEY (`doc_id`),
                               KEY `idx_ip_document_ip` (`ip_id`),
                               KEY `idx_ip_document_uploader` (`upload_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权文档表';

-- 知识产权续费记录表（ip_renew_record）
CREATE TABLE `ip_renew_record` (
                                   `renew_id`        BIGINT        NOT NULL AUTO_INCREMENT COMMENT '续费记录唯一主键',
                                   `ip_id`           BIGINT        NOT NULL COMMENT '关联知识产权ID（application_id）',
                                   `ip_type`         TINYINT       NOT NULL COMMENT '知识产权类型：1-专利 2-商标',
                                   `ip_name`         VARCHAR(100)  NOT NULL COMMENT '知识产权名称（冗余）',
                                   `renew_amount`    DECIMAL(10,2) NOT NULL COMMENT '续费金额（元）',
                                   `renew_user_id`   BIGINT        NOT NULL COMMENT '续费人用户ID',
                                   `renew_dept_id`   BIGINT        NOT NULL COMMENT '所属部门/团队ID',
                                   `renew_time`      DATE          NOT NULL COMMENT '续费提醒日期（创建日期）',
                                   `renew_until`     DATE          NOT NULL COMMENT '最迟续费日期',
                                   `renew_proof_url` VARCHAR(255)  NULL COMMENT '续费凭证附件路径',
                                   `renew_status`    VARCHAR(200)  NULL COMMENT '续费备注',
                                   `valid_until`     DATE          NOT NULL COMMENT '续费后下次到期日期',
                                   PRIMARY KEY (`renew_id`),
                                   KEY `idx_renew_ip` (`ip_id`),
                                   KEY `idx_renew_user` (`renew_user_id`),
                                   KEY `idx_renew_dept` (`renew_dept_id`),
                                   KEY `idx_renew_until` (`renew_until`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权续费记录表';

-- 系统操作日志表（sys_operation_log）
CREATE TABLE `sys_operation_log` (
                                     `log_id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '日志唯一主键',
                                     `oper_user_id`   BIGINT      NOT NULL COMMENT '操作人用户ID',
                                     `oper_user_name` VARCHAR(20) NOT NULL COMMENT '操作人真实姓名（冗余）',
                                     `oper_type`      TINYINT     NOT NULL COMMENT '操作类型：1登录 2退出 3新增 4修改 5删除 6查询',
                                     `oper_module`    VARCHAR(50) NOT NULL COMMENT '操作模块',
                                     `oper_content`   VARCHAR(200) NOT NULL COMMENT '操作内容',
                                     `oper_time`      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
                                     `oper_ip`        VARCHAR(20) NULL COMMENT '操作人IP地址',
                                     `oper_result`    TINYINT     NOT NULL COMMENT '操作结果：0失败 1成功',
                                     PRIMARY KEY (`log_id`),
                                     KEY `idx_oper_user_time` (`oper_user_id`, `oper_time`),
                                     KEY `idx_oper_module` (`oper_module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- 变更记录表（ip_change）
CREATE TABLE `ip_change` (
                             `history_id`     BIGINT      NOT NULL AUTO_INCREMENT COMMENT '自增ID（变更记录唯一标识）',
                             `ip_id`          BIGINT      NOT NULL COMMENT '关联的application_id',
                             `change_field`   VARCHAR(50) NOT NULL COMMENT '变更字段',
                             `old_value`      TEXT        NULL COMMENT '变更前值',
                             `new_value`      TEXT        NULL COMMENT '变更后值',
                             `change_user_id` INT         NOT NULL COMMENT '变更人ID',
                             `change_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
                             `change_reason`  VARCHAR(200) NULL COMMENT '变更原因（可选）',
                             PRIMARY KEY (`history_id`),
                             KEY `idx_ip_change_ip_field_time` (`ip_id`, `change_field`, `change_time`),
                             KEY `idx_ip_change_user_time` (`change_user_id`, `change_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权变更记录表';

SET FOREIGN_KEY_CHECKS = 1;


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
