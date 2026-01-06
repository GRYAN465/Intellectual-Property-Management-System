package com.GJSMZ.patent.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 审批操作请求DTO
 */
@Data
@Accessors(chain = true)
public class ApprovalActionDTO {

    @NotNull(message = "申请ID不能为空")
    private Long applicationId;

//    @NotNull(message = "角色编码不能为空")
    private Long approverRoleCode;

    @NotNull(message = "审批动作不能为空")
    private Integer approvalAction;

    @Size(max = 200, message = "审批意见长度不能超过200个字符")
    private String approvalOpinion;

//    @NotNull(message = "申请人id不能为空")
    private Long approverId;
}
