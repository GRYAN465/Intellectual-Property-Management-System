package com.GJSMZ.patent.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RenewAmountImportResultDTO {
    /** 总行数（不含表头） */
    private int totalRows;

    /** 成功更新条数 */
    private int successRows;

    /** 失败条数 */
    private int failedRows;

    /** 失败明细（行号从 2 开始，含表头） */
    private List<String> errors = new ArrayList<>();
}

