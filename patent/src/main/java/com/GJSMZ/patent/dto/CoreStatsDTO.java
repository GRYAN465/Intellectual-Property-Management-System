package com.GJSMZ.patent.dto;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wzt
 */
@Data
public class CoreStatsDTO {
    // 总产权数
    private Integer totalIpCount;
    // 活跃用户数
    private Integer activeUserCount;
    // 总计维护成本（元）
    private BigDecimal totalMaintainCost;
    //产权状态
    private IpStatusRatioDTO ipStatusRatio;
    //待审批项
    private List<PendingPatentDTO> pendingPatentsList;

    @Data
    public static class IpStatusRatioDTO {
        private Integer valid;   // 有效产权数
        private Integer expired; // 过期产权数
        private Integer waiter;  //待续费产权费
    }
    @Data
    public static class PendingPatentDTO {
        private Integer id;
        // 产权ID
        private String patentName;
        // 专利名称
        private String applicant;
        // 申请人
        private String applyTime;
        // 申请时间（yyyy-MM-dd）
        private String status;
        // 状态（如"待审核"）
//        public PendingPatentDTO(int i, String number, String number1, String number2) {
//            setId(i);setApplicant(number);setPatentName(number1);setApplyTime(number2);setStatus("待审批");
//        }

    }
}