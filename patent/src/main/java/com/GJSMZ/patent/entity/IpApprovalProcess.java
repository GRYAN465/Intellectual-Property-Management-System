package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("ip_approval_process")
public class IpApprovalProcess implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "process_id", type = IdType.AUTO)
    private Long processId;

    /** 关联申请ID */
    private Long applicationId;

    /** 审批人角色编码：LEADER/ADMIN */
    private String approverRoleCode;

    /** 审批人用户ID */
    private Long approverId;

    /** 审批动作：1-通过，2-驳回 */
    private Integer approvalAction;

    /** 审批意见 */
    private String approvalOpinion;

    /** 审批时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime approvalTime;
}
