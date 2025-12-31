package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Data
@TableName("ip_trademark")
public class IpTrademark implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "application_id")
    private Long applicationId;

    /** 商标注册号 */
    private String trademarkNo;

    /** 知识产权名称 */
    private String ipName;

    /** 代理人姓名 */
    private String agentName;

    /** 申请费 */
    private BigDecimal applicationFee;

    /** 核准注册日 */
    private LocalDate approvalRegDate;

    /** 到期日（有效期截止日） */
    private LocalDate expireDate;

    /** 法定有效期（年），默认10年 */
    private Integer legalValidityPeriod;

    /** 权利主体（商标权人） */
    private String rightSubject;

    /** 商标状态 */
    private String agencyState;

    /** 知识产权状态：1-私密，2-组员可查看，3-公开 */
    private Integer previewStatus;
}
