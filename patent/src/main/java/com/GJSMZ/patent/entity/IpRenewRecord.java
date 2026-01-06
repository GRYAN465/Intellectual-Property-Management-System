package com.GJSMZ.patent.entity;

import lombok.Data;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("ip_renew_record")
public class IpRenewRecord implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** 续费记录唯一主键 */
    @TableId(value = "renew_id", type = IdType.AUTO)
    private Long renewId;

    /** 关联知识产权ID（application_id） */
    private Long ipId;

    /** 知识产权名称（冗余） */
    private String ipName;

    /** 续费金额（元） */
    private BigDecimal renewAmount;

    /** 续费人用户ID */
    private Long renewUserId;

    /** 所属部门/团队ID */
    private Long renewDeptId;

    /** 续费提醒日期（创建日期） */
    private LocalDate renewTime;

    /** 最迟续费日期 */
    private LocalDate renewUntil;

    /** 续费凭证附件路径 */
    private String renewProofUrl;

    /** 续费备注 */
    private String renewStatus;

    /** 续费后下次到期日期 */
    private LocalDate validUntil;

    /** 知识产权类型：1-专利 2-商标 */
    private Integer ipType;
}