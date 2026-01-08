package com.GJSMZ.patent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批流程总览DTO
 */
@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApprovalProcessOverviewDTO {

    /**
     * 申请单ID
     */
    private Long applicationId;

    /**
     * 当前步骤（从0开始）
     */
    private Integer currentStep;

    /**
     * 是否被驳回
     */
    private Boolean isRejected;

    /**
     * 步骤详情列表
     */
    private List<ApprovalStepDetailDTO> stepDetails;


    /**
     * 驳回原因（当isRejected为true时有值）
     */
    private String rejectReason;

}
