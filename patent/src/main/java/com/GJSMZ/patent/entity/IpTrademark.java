package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商标表实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("ip_trademark")
public class IpTrademark implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联申请ID（主键，外键关联 ip_application.application_id）
     */
    @TableId(value = "application_id", type = IdType.INPUT)
    private Long applicationId;

    /**
     * 商标注册号（官方唯一编号，如第 12345678 号）
     */
    @TableField("trademark_no")
    private String trademarkNo;

    /**
     * 知识产权名称
     */
    @TableField("ip_name")
    private String ipName;

    /**
     * 代理人姓名
     */
    @TableField("agent_name")
    private String agentName;

    /**
     * 申请费
     */
    @TableField("application_fee")
    private BigDecimal applicationFee;

    /**
     * 核准注册日
     */
    @TableField("approval_reg_date")
    private LocalDate approvalRegDate;

    /**
     * 到期日（有效期截止日）
     */
    @TableField("expire_date")
    private LocalDate expireDate;

    /**
     * 法定有效期（年），默认 10 年
     */
    @TableField(value = "legal_validity_period", fill = FieldFill.INSERT)
    private Integer legalValidityPeriod = 10;

    /**
     * 权利主体（商标权人）
     */
    @TableField("right_subject")
    private String rightSubject;

    /**
     * 代理状态：1-正常 2-未过期待缴费 3-过期
     */
    @TableField("Agency_state")
    private Integer agencyState;

    /**
     * 知识产权状态：1-私密，2-组员可查看，3-公开
     */
    @TableField("preview_status")
    private Integer previewStatus;

    /**
     * 上次缴费金额
     */
    @TableField("annual_fee_amount")
    private BigDecimal annualFeeAmount;

    /**
     * 代理机构名称
     */
    @TableField("agency_name")
    private String agencyName;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}