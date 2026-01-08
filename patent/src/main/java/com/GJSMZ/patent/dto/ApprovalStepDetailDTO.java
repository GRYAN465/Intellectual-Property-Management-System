package com.GJSMZ.patent.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 审批步骤详情DTO
 */
@Data
@Accessors(chain = true)
public class ApprovalStepDetailDTO {

    /**
     * 步骤序号（从0开始）
     */
    private Integer step;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime time;

    /**
     * 审批人姓名
     */
    private String approver;

    /**
     * 审批意见/备注
     */
    private String comment;

    /**
     * 审批人ID（可选字段，便于关联用户详情）
     */
    private Long approverId;

}
