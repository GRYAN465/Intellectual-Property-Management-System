package com.GJSMZ.patent.approval;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 审批结果
 */
@Data
@Accessors(chain = true)
public class ApprovalResult {

//    @Schema(description = "是否成功")
    private boolean success = false;

//    @Schema(description = "结果消息")
    private String message;

//    @Schema(description = "申请ID")
    private Long applicationId;

//    @Schema(description = "新状态")
    private String newState;

//    @Schema(description = "审批记录ID")
    private Long processId;

//    @Schema(description = "完成时间")
    private LocalDateTime completeTime = LocalDateTime.now();

//    @Schema(description = "错误码")
    private String errorCode;

//    @Schema(description = "错误详情")
    private String errorDetail;

//    @Schema(description = "是否可重试")
    private boolean retryable = false;

    /**
     * 成功结果
     */
    public static ApprovalResult success(Long applicationId, String newState, Long processId) {
        return new ApprovalResult()
                .setSuccess(true)
                .setMessage("审批成功")
                .setApplicationId(applicationId)
                .setNewState(newState)
                .setProcessId(processId);
    }

    /**
     * 失败结果
     */
    public static ApprovalResult error(String errorCode, String message) {
        return new ApprovalResult()
                .setSuccess(false)
                .setErrorCode(errorCode)
                .setMessage(message);
    }

    /**
     * 失败结果（可重试）
     */
    public static ApprovalResult retryableError(String errorCode, String message) {
        return new ApprovalResult()
                .setSuccess(false)
                .setErrorCode(errorCode)
                .setMessage(message)
                .setRetryable(true);
    }
}
