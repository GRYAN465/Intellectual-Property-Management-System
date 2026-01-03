package com.GJSMZ.patent.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wzt
 */
@Data
public class AnnualReportDTO {

    // 年度核心统计
    private Integer newApplyCount;
    // 年新申请产权数
    private Integer renewOrderCount;
    // 年续订订单数
    private BigDecimal annualMaintainCost;
    // 年维护成本（元）
    private BigDecimal annualRegisterCost;

    private ThreeYearTrendDTO threeYearTrend;
    // 三年趋势
    private MonthlyTrendDTO monthlyTrend;
    // 月度趋势


    private List<TeamDataDTO> teamData;
    // 团队数据列表
    private List<IpRatioDataDTO> ipRatioData;
    // 产权分类数据

    // ThreeYearTrendDTO（三年趋势）
    @Data
    public static class ThreeYearTrendDTO {
        private List<Integer> newApply;
        // 三年新申请数
        private List<Integer> maintainCost;
        // 三年维护成本
        private List<String> years;
        // 对应的年份
    }
    // MonthlyTrendDTO（月度趋势）
    @Data
    public static class MonthlyTrendDTO {
        private List<Integer> monthApply;
        // 每月申请数
        private List<Integer> monthCost;
        // 每月维护成本
        private List<String> months;
        // 月份（1-12）
    }
    // TeamDataDTO（团队数据）
    @Data
    public static class TeamDataDTO {
        private String teamName;
        // 团队名称
        private Integer applyCount;
        // 申请数
        private Integer renewCount;
        // 续展数
        private BigDecimal cost;
        // 成本（元）
    }
    // IpRatioDataDTO（产权分类数据）
    @Data
    public static class IpRatioDataDTO {
        private String ipType;
        // 知识产权类型（如"专利"）
        private Integer count;
        // 数量
        private BigDecimal fee;
        // 续费额（元）
        private String color;
        // 图表颜色（16进制）
    }
}









