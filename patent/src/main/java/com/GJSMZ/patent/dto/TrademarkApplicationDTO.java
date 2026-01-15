package com.GJSMZ.patent.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 商标申请表单DTO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = false)
public class TrademarkApplicationDTO {

    // ========== 基本信息 ==========

    /** 知识产权名称（商标名称） */
    @NotBlank(message = "商标名称不能为空")
    @Size(max = 200, message = "商标名称长度不能超过200个字符")
    private String ipName;

    /** 申请人ID */
    @NotNull(message = "申请人ID不能为空")
    private Long applicantId;

    /** 申请部门ID */
    @NotNull(message = "申请部门ID不能为空")
    private Long applyDeptId;

    // ========== 商标信息 ==========

    /** 商标注册号（官方唯一编号，如：第 12345678 号） */
    @Size(max = 50, message = "商标注册号长度不能超过50个字符")
    @NotNull(message = "商标注册号不能为空")
    private String trademarkNo;

    /** 权利主体（商标权人） */
    @NotBlank(message = "商标权人不能为空")
    @Size(max = 200, message = "商标权人长度不能超过200个字符")
    private String rightSubject;

    /** 代理机构名称 */
    @Size(max = 200, message = "代理机构名称长度不能超过200个字符")
    private String agencyName;

    /** 代理人姓名 */
    @Size(max = 50, message = "代理人姓名长度不能超过50个字符")
    private String agentName;

    /** 申请费 */
    private BigDecimal applicationFee;

    /** 核准注册日 */
    @NotNull(message = "核准注册日不能为空")
    private LocalDate approvalRegDate;

    /** 到期日（有效期截止日） */
    @NotNull(message = "到期日不能为空")
    private LocalDate expireDate;

    /** 法定有效期（年），默认 10 年 */
    @NotNull(message = "法定有效期不能为空")
    @Min(value = 1, message = "法定有效期至少1年")
    @Max(value = 50, message = "法定有效期不能超过50年")
    private Integer legalValidityPeriod = 10;

    /** 代理状态：1-正常 2-未过期待缴费 3-过期 */
    @NotNull(message = "代理状态不能为空")
    @Min(value = 1, message = "代理状态值不合法")
    @Max(value = 3, message = "代理状态值不合法")
    private Integer agencyState = 1;

    /** 上次缴费金额 */
    private BigDecimal annualFeeAmount;

    // ========== 其他信息 ==========

    /** 备注 */
    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    private String remark;

    // ========== 权限状态 ==========

    /** 预览状态：1-私密，2-组员可查看，3-公开 */
    @NotNull(message = "预览状态不能为空")
    @Min(value = 1, message = "预览状态值不合法")
    @Max(value = 3, message = "预览状态值不合法")
    private Integer previewStatus = 1;


    /**
     * 文档名
     */
    private String docName;

    /**
     * 文档扩展名
     */
    private String docType;


    /**
     * 文档大小
     */
    private int docSize;

}