package com.GJSMZ.patent.dto;

import lombok.Data;

import java.util.List;

/**
 * 待续费产权列表 + 消息统计DTO
 * @author wzt
 */
@Data
public class GeRenXuDTO {
    // 待续费列表数据
    private List<RenewItem> data;
    // 待续费数量
    private Integer pendingCount;
    // 撤销数量
    private Integer cancelledCount;

    /**
     * 待续费列表子项
     */
    @Data
    public static class RenewItem {
        // 产权ID
        private Long applicationId;
        // 产权原始类型 (1=专利，2=商标，3=著作权)
        private Integer ipType;
        // 产权名称
        private String propertyName;
        // 续费状态（1=待续费）
        private Integer renewStatus;
        // 续费截止日期
        private String renewDeadline;
    }
}
