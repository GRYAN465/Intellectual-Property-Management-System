package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.PatentApplicationDTO;

public interface PatentService {

    /**
     * 提交专利申请
     * @return 识别申请唯一id
     */
    Long submitApplication(PatentApplicationDTO dto);
}
