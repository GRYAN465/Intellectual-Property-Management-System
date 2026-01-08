package com.GJSMZ.patent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 审批流程单条记录 DTO
 */
@Data
public class ApprovalProcessItemDTO {
    /**
     * 流程ID
     */
    private Long processId;

    /**
     * 关联申请ID
     */
    private Long applicationId;

    /**
     * 审批人角色编码（0/1/2）
     */
    private Integer approverRoleCode;

    /**
     * 审批人用户名
     */
    private String approverName;

    /**
     * 审批人用户ID
     */
    private Long approverId;

    /**
     * 审批动作：1-通过，2-驳回
     */
    private Integer approvalAction;

    /**
     * 审批意见
     */
    private String approvalOpinion;

    /**
     * 审批时间（格式化返回，如：2026-01-07 14:30:00）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime approvalTime;
}
