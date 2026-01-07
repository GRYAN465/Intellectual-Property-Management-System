package com.GJSMZ.patent.dto;

import lombok.Data;
import java.util.List;

/**
 * 单个申请单的审批流程汇总 DTO
 */
@Data
public class ApplicationApprovalProcessDTO {
    /**
     * 申请单ID（核心关联字段）
     */
    private Long applicationId;

    /**
     * 该申请单的所有审批记录（按审批时间排序）
     */
    private List<ApprovalProcessItemDTO> approvalProcessList;

    /**
     * 当前步骤
     */
    private Integer currentStep;

    /**
     * 0-驳回
     */
    private Boolean isEnter = true;

    /**
     * 最新审批时间（非数据库字段，方便前端展示）
     */
    private String latestApprovalTime;
}
