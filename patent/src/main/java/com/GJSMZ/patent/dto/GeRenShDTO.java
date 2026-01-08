package com.GJSMZ.patent.dto;

import lombok.Data;

import java.util.List;

/**
 * 个人申请产权列表 + 消息统计DTO
 * @author wzt
 */
@Data
public class GeRenShDTO {
    // 产权列表数据
    private List<ApplyItem> data;
    // 待审批数量
    private Integer pendingCount;
    // 驳回数量
    private Integer rejectedCount;
    private Integer waitingCount;
    /**
     * 产权列表子项
     */
    @Data
    public static class ApplyItem {
        // 产权ID
        private Long applicationId;
        // 产权原始类型 (1=专利，2=商标，3=著作权)
        private Integer ipType;
        // 产权名称
        private String propertyName;
        // 产权分类（发明专利/实用新型/外观设计）
        private String propertyType;
        // 审批状态（1=待审批 2=已通过 3=已驳回）
        private Integer approvalStatus;
    }
}
