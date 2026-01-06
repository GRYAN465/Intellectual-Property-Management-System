package com.GJSMZ.patent.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 知识产权详情视图对象
 * 聚合了 ip_application_submit 及 ip_patent/ip_trademark/ip_copyright 的所有字段
 */
@Data
public class IpDetailVO {
    // --- 基础信息 (来自 ip_application_submit + sys_user + sys_dept) ---
    private Long applicationId;
    private String ipName;
    private Integer ipType;       // 1=PATENT, 2=TRADEMARK, 3=COPYRIGHT
    private Long applicantId;
    private String applicantName;
    private Long applyDeptId;
    private String deptName;
    private LocalDateTime applyTime;
    private Integer approvalStatus;
    private Integer currentStep;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // --- 专利特有 (来自 ip_patent) ---
    private String applicationNumber;
    private String publicationNumber;
    private LocalDate publicationDate;
    private String classificationCode;
    private String certificateNumber;
    private String countryRegion;
    private String legalStatus;
    private Integer patentType;

    // --- 商标特有 (来自 ip_trademark) ---
    private String trademarkNo;
    private LocalDate approvalRegDate;
    private Integer legalValidityPeriod;
    private String rightSubject;

    // --- 著作权特有 (来自 ip_copyright) ---
    private Integer workType;
    private String authors;
    private Integer authorCount;
    private String firstAuthor;
    private String copyrightOwner;
    private Integer ownerType;
    private Integer protectionPeriod;
    private BigDecimal registrationFee;
    private LocalDate publishDate;
    private Integer copyrightState; // 1-过期 0-未过期

    // --- 通用/重叠字段 (来自各子表) ---
    private BigDecimal annualFeeAmount; // 专利、商标
    private BigDecimal applicationFee;  // 专利、商标
    private Integer agencyState;        // 专利、商标
    private Integer previewStatus;      // 专利、商标、著作权
    private Date expireDate;            // 专利、商标、著作权
    private String agencyName;          // 商标、著作权
    private String agentName;           // 商标、著作权
    private String remark;              // 专利、著作权
}
