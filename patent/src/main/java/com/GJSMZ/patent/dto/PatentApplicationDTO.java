package com.GJSMZ.patent.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 专利申请表单DTO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = false)
public class PatentApplicationDTO {

    // ========== 基本信息 ==========

    /** 知识产权名称 */
    @NotBlank(message = "知识产权名称不能为空")
    @Size(max = 200, message = "知识产权名称长度不能超过200个字符")
    private String ipName;

    /** 申请人ID */
    @NotNull(message = "申请人ID不能为空")
    private Long applicantId;

    /** 申请部门ID */
    @NotNull(message = "申请部门ID不能为空")
    private Long applyDeptId;

    // ========== 专利信息 ==========

    /** 申请号 */
    @Size(max = 50, message = "申请号长度不能超过50个字符")
    private String applicationNumber;

    /** 公开号 */
    @Size(max = 50, message = "公开号长度不能超过50个字符")
    private String publicationNumber;

    /** 公开日 */
    private LocalDate publicationDate;

    /** 专利分类号（IPC分类号） */
    @Size(max = 20, message = "专利分类号长度不能超过20个字符")
    private String classificationCode;

    /** 专利证书号 */
    @Size(max = 50, message = "专利证书号长度不能超过50个字符")
    private String certificateNumber;

    /** 国别/地区，默认CN */
    @Size(max = 10, message = "国别/地区长度不能超过10个字符")
    private String countryRegion = "CN";

    /** 法律状态：受理、实审、授权、无效等 */
    @Size(max = 20, message = "法律状态长度不能超过20个字符")
    private String legalStatus = "受理";

    /** 专利类型：1-发明专利 2-实用新型 3-外观设计 */
    @NotNull(message = "专利类型不能为空")
    private Integer patentType;

    /** 申请费 */
    private BigDecimal applicationFee;

    /*备注*/
    private String remark;

    /** 年费金额 */
    @NotNull(message = "年费金额不能为空")
    private BigDecimal annualFeeAmount;

    /** 到期时间 */
    @NotNull(message = "到期时间不能为空")
    private Date expireDate;

    // ========== 状态配置 ==========

    /** 代理状态：1-正常 2-未过期待缴费 3-过期 */
    private Integer agencyState = 1;

    /** 预览状态：1-私密，2-组员可查看，3-公开 */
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