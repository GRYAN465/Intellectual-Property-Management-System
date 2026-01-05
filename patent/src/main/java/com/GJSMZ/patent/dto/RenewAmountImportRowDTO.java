package com.GJSMZ.patent.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RenewAmountImportRowDTO {
    /** 知识产权ID（application_id） */
    private Long ipId;

    /** 知识产权类型：1-专利 2-商标 */
    private Integer ipType;

    /** 金额 */
    private BigDecimal amount;
}
