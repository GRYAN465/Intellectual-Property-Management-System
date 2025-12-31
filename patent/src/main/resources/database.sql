-- MySQL 8.x
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =========================
-- 1) 角色信息表 sys_role
-- =========================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
                            `role_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色唯一主键',
                            `role_name` VARCHAR(20) NOT NULL COMMENT '角色名称',
                            `role_code` VARCHAR(20) NOT NULL COMMENT '角色编码（唯一）',
                            `description` VARCHAR(100) NULL COMMENT '角色描述',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            PRIMARY KEY (`role_id`),
                            UNIQUE KEY `uk_sys_role_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色信息表';

-- =========================
-- 2) 用户信息表 sys_user
-- =========================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
                            `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一主键',
                            `user_name` VARCHAR(50) NOT NULL COMMENT '用户名（登录账号，唯一）',
                            `real_name` VARCHAR(20) NOT NULL COMMENT '真实姓名',
                            `password` VARCHAR(100) NOT NULL COMMENT '加密密码',
                            `role_id` BIGINT NOT NULL COMMENT '角色主键关联（未加外键）',
                            `phone` VARCHAR(11) NULL COMMENT '手机号码',
                            `email` VARCHAR(50) NULL COMMENT '邮箱',
                            `status` TINYINT NOT NULL DEFAULT 1 COMMENT '用户状态：0-禁用，1-正常',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `update_time` DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            PRIMARY KEY (`user_id`),
                            UNIQUE KEY `uk_sys_user_user_name` (`user_name`),
                            KEY `idx_sys_user_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- =========================
-- 3) 部门/团队表 sys_dept
-- =========================
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
                            `dept_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门唯一主键',
                            `dept_name` VARCHAR(50) NOT NULL COMMENT '部门/团队名称',
                            `leader_id` BIGINT NOT NULL COMMENT '部门负责人用户ID（未加外键）',
                            `status` TINYINT NOT NULL DEFAULT 1 COMMENT '部门状态：0-禁用，1-正常',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            PRIMARY KEY (`dept_id`),
                            KEY `idx_sys_dept_leader_id` (`leader_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门/团队表';

-- =========================
-- 4) 部门-角色关联表 dept_user_relation
-- =========================
DROP TABLE IF EXISTS `dept_user_relation`;
CREATE TABLE `dept_user_relation` (
                                      `relation_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
                                      `dept_id` BIGINT NOT NULL COMMENT '关联部门ID（未加外键）',
                                      `user_id` BIGINT NOT NULL COMMENT '关联用户ID（文档写“关联角色”，但字段名为 user_id；未加外键）',
                                      `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                      PRIMARY KEY (`relation_id`),
                                      KEY `idx_dept_user_relation_dept_id` (`dept_id`),
                                      KEY `idx_dept_user_relation_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门-用户关联表';

-- =========================
-- 5) 知识产权申请提交表 _application_submit
-- =========================
DROP TABLE IF EXISTS `_application_submit`;
CREATE TABLE `_application_submit` (
                                       `application_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
                                       `ip_type` TINYINT NOT NULL COMMENT '知识产权类型：1-专利，2-商标，3-著作权',
                                       `ip_name` VARCHAR(100) NOT NULL COMMENT '知识产权名称',
                                       `applicant_id` BIGINT NOT NULL COMMENT '申请人ID（未加外键）',
                                       `apply_dept_id` BIGINT NOT NULL COMMENT '申请部门ID（未加外键）',
                                       `apply_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
                                       `approval_status` TINYINT NOT NULL DEFAULT 0 COMMENT '审批状态：0-待审核，1-已提交',
                                       `current_step` TINYINT NOT NULL DEFAULT 1 COMMENT '当前步骤：1-申请，2-组长审批，3-管理员审批',
                                       `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       PRIMARY KEY (`application_id`),
                                       KEY `idx_app_submit_applicant_id` (`applicant_id`),
                                       KEY `idx_app_submit_apply_dept_id` (`apply_dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权申请提交表';

-- =========================
-- 6) 审批流程记录表 _approval_process
-- =========================
DROP TABLE IF EXISTS `_approval_process`;
CREATE TABLE `_approval_process` (
                                     `process_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流程ID',
                                     `application_id` BIGINT NOT NULL COMMENT '关联申请ID（未加外键）',
                                     `approver_role_code` VARCHAR(20) NOT NULL COMMENT '审批人角色编码：LEADER/ADMIN',
                                     `approver_id` BIGINT NOT NULL COMMENT '审批人用户ID（未加外键）',
                                     `approval_action` TINYINT NOT NULL COMMENT '审批动作：1-通过，2-驳回',
                                     `approval_opinion` VARCHAR(200) NULL COMMENT '审批意见',
                                     `approval_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
                                     PRIMARY KEY (`process_id`),
                                     KEY `idx_approval_process_application_id` (`application_id`),
                                     KEY `idx_approval_process_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程记录表';

-- =========================
-- 7) 专利申请扩展表 ip_patent
-- =========================
DROP TABLE IF EXISTS `ip_patent`;
CREATE TABLE `ip_patent` (
                             `application_id` BIGINT NOT NULL COMMENT '关联申请ID（主键；未加外键）',
                             `ip_name` VARCHAR(100) NOT NULL COMMENT '知识产权名称',
                             `application_number` VARCHAR(100) NOT NULL COMMENT '申请号',
                             `publication_number` VARCHAR(50) NULL COMMENT '公开号',
                             `publication_date` DATE NULL COMMENT '公开日',
                             `classification_code` VARCHAR(50) NULL COMMENT '专利分类号（IPC）',
                             `certificate_number` VARCHAR(50) NULL COMMENT '专利证书号',
                             `country_region` CHAR(2) NOT NULL DEFAULT 'CN' COMMENT '国别/地区',
                             `legal_status` VARCHAR(20) NULL COMMENT '法律状态',
                             `annual_fee_amount` DECIMAL(10,2) NULL COMMENT '上次缴费金额',
                             `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             `Agency_state` TINYINT NOT NULL COMMENT '代理状态/缴费状态：1-正常 2-未过期待缴费 3-过期',
                             `preview_status` TINYINT NOT NULL COMMENT '知识产权状态：1-私密 2-组员可查看 3-公开',
                             `application_fee` DECIMAL(10,2) NULL COMMENT '申请费',
                             PRIMARY KEY (`application_id`),
                             UNIQUE KEY `uk_ip_patent_certificate_number` (`certificate_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专利申请扩展表';

-- =========================
-- 8) 商标表 ip_trademark
-- =========================
DROP TABLE IF EXISTS `ip_trademark`;
CREATE TABLE `ip_trademark` (
                                `application_id` BIGINT NOT NULL COMMENT '关联申请ID（主键；未加外键）',
                                `trademark_no` VARCHAR(50) NOT NULL COMMENT '商标注册号（唯一）',
                                `ip_name` VARCHAR(100) NOT NULL COMMENT '知识产权名称',
                                `agent_name` VARCHAR(50) NULL COMMENT '代理人姓名',
                                `application_fee` DECIMAL(10,2) NULL COMMENT '申请费',
                                `approval_reg_date` DATE NOT NULL COMMENT '核准注册日',
                                `expire_date` DATE NOT NULL COMMENT '到期日（有效期截止日）',
                                `legal_validity_period` INT NOT NULL DEFAULT 10 COMMENT '法定有效期（年）',
                                `right_subject` VARCHAR(200) NULL COMMENT '权利主体（商标权人）',
                                `Agency_state` TINYINT NOT NULL COMMENT '代理状态/缴费状态：1-正常 2-未过期待缴费 3-过期',
                                `preview_status` TINYINT NOT NULL COMMENT '知识产权状态：1-私密 2-组员可查看 3-公开',
                                `annual_fee_amount` DECIMAL(10,2) NULL COMMENT '上次缴费金额',
                                `agency_name` VARCHAR(100) NULL COMMENT '代理机构名称',
                                PRIMARY KEY (`application_id`),
                                UNIQUE KEY `uk_ip_trademark_trademark_no` (`trademark_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商标申请扩展表';

-- =========================
-- 9) 著作权表 ip_copyright
-- =========================
DROP TABLE IF EXISTS `ip_copyright`;
CREATE TABLE `ip_copyright` (
                                `application_id` BIGINT NOT NULL COMMENT '关联申请ID（主键；未加外键）',
                                `ip_name` VARCHAR(100) NOT NULL COMMENT '知识产权名称',
                                `work_type` TINYINT NOT NULL COMMENT '作品类型：1-文字，2-口述，…14-软件',
                                `authors` TEXT NULL COMMENT '作者列表（JSON）',
                                `author_count` INT NOT NULL DEFAULT 1 COMMENT '作者数量',
                                `first_author` VARCHAR(50) NULL COMMENT '第一作者',
                                `copyright_owner` VARCHAR(200) NULL COMMENT '著作权人（权利主体）',
                                `owner_type` TINYINT NULL COMMENT '权利人类型：1-自然人 2-法人 3-其他组织',
                                `protection_period` INT NULL COMMENT '保护期限（年）',
                                `agency_name` VARCHAR(100) NULL COMMENT '代理机构名称',
                                `agent_name` VARCHAR(50) NULL COMMENT '代理人姓名',
                                `registration_fee` DECIMAL(10,2) NULL COMMENT '登记费',
                                `publish_date` DATE NOT NULL COMMENT '发表日',
                                `expire_date` DATE NOT NULL COMMENT '到期日（保护期截止日）',
                                `Copyright_state` TINYINT NOT NULL COMMENT '状态：1-正常 2-未过期待缴费 3-过期',
                                `preview_status` TINYINT NOT NULL COMMENT '知识产权状态：1-私密 2-组员可查看 3-公开',
                                PRIMARY KEY (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='著作权申请扩展表';

-- =========================
-- 10) 知识产权文档表 ip_document
-- =========================
DROP TABLE IF EXISTS `ip_document`;
CREATE TABLE `ip_document` (
                               `doc_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文档唯一主键',
                               `ip_id` BIGINT NOT NULL COMMENT '关联知识产权ID（文档引用 ip_info.ip_id，但未加外键）',
                               `doc_name` VARCHAR(100) NOT NULL COMMENT '文档名称',
                               `doc_type` VARCHAR(20) NOT NULL COMMENT '文档格式',
                               `doc_size` BIGINT NOT NULL COMMENT '文档大小（字节）',
                               `doc_url` VARCHAR(255) NOT NULL COMMENT '文档存储路径/访问地址',
                               `upload_user_id` BIGINT NOT NULL COMMENT '上传人用户ID（未加外键）',
                               `IP_state` TINYINT NOT NULL COMMENT '状态：1-正常 2-未过期待缴费 3-过期',
                               `preview_status` TINYINT NULL COMMENT '预览状态：1-不支持 2-组员可预览 3-公开预览',
                               PRIMARY KEY (`doc_id`),
                               KEY `idx_ip_document_ip_id` (`ip_id`),
                               KEY `idx_ip_document_upload_user_id` (`upload_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权文档表';

-- =========================
-- 11) 知识产权续费记录表 ip_renew_record
-- =========================
DROP TABLE IF EXISTS `ip_renew_record`;
CREATE TABLE `ip_renew_record` (
                                   `renew_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '续费记录唯一主键',
                                   `ip_id` BIGINT NOT NULL COMMENT '关联知识产权ID（文档引用 ip_info.ip_id，但未加外键）',
                                   `ip_name` VARCHAR(100) NOT NULL COMMENT '知识产权名称（冗余）',
                                   `renew_amount` DECIMAL(10,2) NOT NULL COMMENT '续费金额（元）',
                                   `renew_user_id` BIGINT NOT NULL COMMENT '续费人用户ID（未加外键）',
                                   `renew_dept_id` BIGINT NOT NULL COMMENT '所属部门ID（未加外键）',
                                   `renew_time` DATE NOT NULL COMMENT '续费提醒日期',
                                   `renew_until` DATE NOT NULL COMMENT '最迟续费日期',
                                   `renew_proof_url` VARCHAR(255) NULL COMMENT '续费凭证附件路径',
                                   `renew_status` VARCHAR(200) NULL COMMENT '续费备注',
                                   `valid_until` DATE NOT NULL COMMENT '续费后下次到期日期',
                                   PRIMARY KEY (`renew_id`),
                                   KEY `idx_ip_renew_record_ip_id` (`ip_id`),
                                   KEY `idx_ip_renew_record_renew_user_id` (`renew_user_id`),
                                   KEY `idx_ip_renew_record_renew_dept_id` (`renew_dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权续费记录表';

-- =========================
-- 12) 系统操作日志表 sys_operation_log
-- =========================
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
                                     `log_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志唯一主键',
                                     `oper_user_id` BIGINT NOT NULL COMMENT '操作人用户ID（未加外键）',
                                     `oper_user_name` VARCHAR(20) NOT NULL COMMENT '操作人真实姓名（冗余）',
                                     `oper_type` TINYINT NOT NULL COMMENT '操作类型：1-登录 2-退出 3-新增 4-修改 5-删除 6-查询',
                                     `oper_module` VARCHAR(50) NOT NULL COMMENT '操作模块',
                                     `oper_content` VARCHAR(200) NOT NULL COMMENT '操作内容',
                                     `oper_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
                                     `oper_ip` VARCHAR(20) NULL COMMENT '操作人IP地址',
                                     `oper_result` TINYINT NOT NULL COMMENT '操作结果：0-失败 1-成功',
                                     PRIMARY KEY (`log_id`),
                                     KEY `idx_sys_operation_log_oper_user_id` (`oper_user_id`),
                                     KEY `idx_sys_operation_log_oper_time` (`oper_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- =========================
-- 13) 变更记录表（文档未给表名，暂定 ip_change_history）
-- =========================
DROP TABLE IF EXISTS `ip_change_history`;
CREATE TABLE `ip_change_history` (
                                     `history_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增ID（变更记录唯一标识）',
                                     `ip_id` BIGINT NOT NULL COMMENT '关联的IPID（文档引用 ip_info.ip_id，但未加外键）',
                                     `change_field` VARCHAR(50) NOT NULL COMMENT '变更字段',
                                     `old_value` TEXT NULL COMMENT '变更前值',
                                     `new_value` TEXT NULL COMMENT '变更后值',
                                     `change_user_id` INT NOT NULL COMMENT '变更人ID（未加外键）',
                                     `change_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
                                     `change_reason` VARCHAR(200) NULL COMMENT '变更原因',
                                     PRIMARY KEY (`history_id`),
                                     KEY `idx_ip_change_history_ip_field_time` (`ip_id`, `change_field`, `change_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识产权变更记录表';

-- =========================
-- 14) 验证码表 sys_verify_code
-- =========================
DROP TABLE IF EXISTS `sys_verify_code`;
CREATE TABLE `sys_verify_code` (
                                   `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键）',
                                   `target` VARCHAR(50) NOT NULL COMMENT '手机号/邮箱',
                                   `code` VARCHAR(6) NOT NULL COMMENT '验证码',
                                   `type` TINYINT NOT NULL COMMENT '类型：1-注册 2-找回密码',
                                   `expire_time` DATETIME NOT NULL COMMENT '过期时间',
                                   `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   PRIMARY KEY (`id`),
                                   KEY `idx_target_type` (`target`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';

SET FOREIGN_KEY_CHECKS = 1;
