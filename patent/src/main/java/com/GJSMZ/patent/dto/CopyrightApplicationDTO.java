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
 * 著作权申请表单DTO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = false)
public class CopyrightApplicationDTO {

    // ========== 基本信息 ==========

    /** 作品名称 */
    @NotBlank(message = "作品名称不能为空")
    @Size(max = 200, message = "作品名称长度不能超过200个字符")
    private String ipName;

    /** 作品类型：1-文字作品 2-口述作品 3-音乐作品 4-戏剧作品 5-曲艺作品 6-舞蹈作品 7-杂技作品 8-美术作品 9-建筑作品 10-摄影作品 11-电影作品 12-图形作品 13-模型作品 14-其他作品 */
    @NotNull(message = "作品类型不能为空")
    @Min(value = 1, message = "作品类型值不合法")
    @Max(value = 14, message = "作品类型值不合法")
    private Integer workType;

    /** 申请人ID */
    @NotNull(message = "申请人ID不能为空")
    private Long applicantId;

    /** 申请部门ID */
    @NotNull(message = "申请部门ID不能为空")
    private Long applyDeptId;

    // ========== 著作权人信息 ==========

    /** 第一作者 */
    @Size(max = 100, message = "第一作者长度不能超过100个字符")
    private String firstAuthor;

    /** 所有作者（多个作者用逗号分隔） */
    @Size(max = 500, message = "作者列表长度不能超过500个字符")
    private String authors;

    /** 作者数量 */
    @Min(value = 1, message = "作者数量至少为1")
    @Max(value = 50, message = "作者数量不能超过50")
    private Integer authorCount = 1;

    /** 著作权人 */
    @Size(max = 200, message = "著作权人长度不能超过200个字符")
    private String copyrightOwner;

    /** 权利人类型 1-自然人，2-法人，3-其他组织  */
    @Min(value = 1, message = "权利人类型值不合法")
    @Max(value = 3, message = "权利人类型值不合法")
    private Integer ownerType;

    // ========== 登记信息 ==========

    /** 著作权状态：0-未过期 1-过期*/
    @NotNull(message = "著作权状态不能为空")
    private Integer copyrightState = 0;

    /** 保护期限（年） */
    @NotNull(message = "保护期限不能为空")
    @Min(value = 1, message = "保护期限至少1年")
    @Max(value = 100, message = "保护期限不能超过100年")
    private Integer protectionPeriod = 50;

    // ========== 代理信息 ==========

    /** 代理机构名称 */
    @Size(max = 200, message = "代理机构名称长度不能超过200个字符")
    private String agencyName;

    /** 代理人姓名 */
    @Size(max = 50, message = "代理人姓名长度不能超过50个字符")
    private String agentName;

    /** 登记费用 */
    private BigDecimal registrationFee;

    // ========== 日期信息 ==========

    /** 首次发表日期 */
    private LocalDate publishDate;

    /** 著作权到期日期 */
    @NotNull(message = "著作权到期日期不能为空")
    private LocalDate expireDate;

    // ========== 其他信息 ==========

    /** 备注 */
    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    private String remark;

    // ========== 权限状态 ==========

    /** 预览状态：1-私密，2-组员可查看，3-公开 */
    @NotNull(message = "预览状态不能为空")
    @Min(value = 1, message = "预览状态值不合法")
    @Max(value = 3, message = "预览状态值不合法")
    private Integer previewStatus = 3;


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
