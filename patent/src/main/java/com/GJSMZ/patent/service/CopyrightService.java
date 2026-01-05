package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.CopyrightApplicationDTO;
import com.GJSMZ.patent.dto.PatentApplicationDTO;

public interface CopyrightService {
    /**
     * 提交著作权申请
     * @return 识别申请唯一id
     */
    Long submitApplication(CopyrightApplicationDTO dto);
}
