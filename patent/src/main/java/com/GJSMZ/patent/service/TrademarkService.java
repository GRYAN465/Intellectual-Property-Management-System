package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.CopyrightApplicationDTO;
import com.GJSMZ.patent.dto.TrademarkApplicationDTO;

public interface TrademarkService {
    /**
     * 提交商标申请
     * @return 识别申请唯一id
     */
    Long submitApplication(TrademarkApplicationDTO dto);
}
