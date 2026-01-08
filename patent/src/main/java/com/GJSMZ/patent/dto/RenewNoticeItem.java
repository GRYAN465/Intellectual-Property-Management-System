package com.GJSMZ.patent.dto;

import lombok.Data;

import java.util.Date;
//续费提醒查询DTO
@Data
public class RenewNoticeItem {
    private Long ipId;            // application_id
    private String ipName;
    private Integer ipType;       // 1 PATENT, 2 TRADEMARK
    private Long applicantId;
    private Long applyDeptId;
    private Long deptLeaderId;
    private Date expirationTime;
    private String sourceType;    // PATENT/TRADEMARK
    private String deptName;
    private String applicantName;
}

