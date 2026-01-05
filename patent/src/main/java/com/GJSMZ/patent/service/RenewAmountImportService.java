package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.RenewAmountImportResultDTO;
import org.springframework.web.multipart.MultipartFile;

public interface RenewAmountImportService {
    /**
     * 解析续费记录导出同格式的 Excel，从“金额”列取值，回写到专利/商标表的 annual_fee_amount。
     * 仅管理员允许使用（controller 层校验）。
     */
    RenewAmountImportResultDTO importRenewAmounts(MultipartFile file);
}

