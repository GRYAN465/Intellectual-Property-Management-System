package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.UniqueElements;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

/**
 * 专利实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("ip_patent")
public class IpPatent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联申请ID（主键，外键关联 ip_application.application_id）
     */
    @TableId(value = "application_id", type = IdType.INPUT)
    private Long applicationId;

    /**
     * 知识产权名称
     */
    @TableField("ip_name")
    private String ipName;

    /**
     * 申请号
     */
    @TableField("application_number")
    private String applicationNumber;

    /**
     * 公开号（授权前公开的编号）
     */
    @TableField("publication_number")
    private String publicationNumber;

    /**
     * 公开日（授权前公开日期）
     */
    @TableField("publication_date")
    private LocalDate publicationDate;

    /**
     * 专利分类号（IPC 分类号）
     */
    @TableField("classification_code")
    private String classificationCode;

    /**
     * 专利证书号（授权后颁发的证书编号）
     */
    @TableField("certificate_number")
    @UniqueElements
    private String certificateNumber;

    /**
     * 国别/地区（CN/JP/US 等）
     */
    @TableField(value = "country_region", fill = FieldFill.INSERT)
    private String countryRegion = "CN";

    /**
     * 法律状态（受理、实审、授权、无效等）
     */
    @TableField("legal_status")
    private String legalStatus;

    /**
     * 上次缴费金额
     */
    @TableField("annual_fee_amount")
    private BigDecimal annualFeeAmount;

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
     * 申请费
     */
    @TableField("application_fee")
    private BigDecimal applicationFee;

    /**
     * 到期时间
     */
    @TableField(value = "expire_date")
    private Date expireDate;

    /**
     * 专利类型
     */
    @TableField("patent_type")
    private Integer patentType;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}