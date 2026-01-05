package com.GJSMZ.patent.dto;

import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class IpRenewDTO {
    @NotNull(message = "知识产权ID不能为空")
    private Long ipId;          // 要续费的知识产权ID（application_id / ip_id）

    @NotNull(message = "续费金额不能为空")
    private BigDecimal renewAmount; // 续费金额（元）

    @NotNull(message = "最迟续费日期不能为空")
    private Date renewUntil;      // 最迟续费日期

    @NotNull(message = "续费后到期时间不能为空")
    private Date validUntil;      // 续费后新到期时间

    private String renewProofUrl; // 续费凭证路径（可选）

    private String renewStatus;   // 续费备注（可选）

    @NotNull(message = "续费人ID不能为空")
    private Long renewUserId;     // 续费人ID

    @NotNull(message = "续费部门ID不能为空")
    private Long renewDeptId;     // 续费部门ID
}
