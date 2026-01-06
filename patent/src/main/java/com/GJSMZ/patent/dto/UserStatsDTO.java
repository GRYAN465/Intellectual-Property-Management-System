package com.GJSMZ.patent.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 个人核心统计数据DTO
 * @author wzt
 */
@Data
public class UserStatsDTO {
    // 个人申请专利数
    private Integer personalApplyCount;
    // 团队申请专利数
    private Integer teamApplyCount;
    // 个人续费金额
    private BigDecimal personalRenewAmount;

    private Integer isAdmin;
}
