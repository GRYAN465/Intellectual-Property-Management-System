package com.GJSMZ.patent.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("ip_application_submit")
public class IpApplicationSubmit implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "application_id", type = IdType.AUTO)
    private Long applicationId;

    /** 知识产权类型，1-专利，2-商标，3-著作权 */
    private Integer ipType;

    /** 知识产权名称 */
    private String ipName;

    /** 申请人ID */
    private Long applicantId;

    /** 申请部门ID */
    private Long applyDeptId;

    /** 申请时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime applyTime;

    /** 审批状态：0-待审核，1-通过 2-驳回 */
    private Integer approvalStatus;

    /* 当前步骤：0-草稿 1-申请，2-组长审批，3-管理员审批，4-已入库 5-驳回*/
    private Integer currentStep;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
