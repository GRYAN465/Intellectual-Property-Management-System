package com.GJSMZ.patent.dto;

import lombok.Data;

/**
 * 知识产权申请VO
 */
@Data
public class IpApplicationSubmitVO {
    private Long applicationId;    // 申请ID
    private Integer ipType;        // 类型：1-专利 2-商标 3-著作权
    private String ipName;         // 名称
    private String applicantName;  // 申请人姓名
    private String deptName;       // 申请部门名称
    private Integer approvalStatus; // 审批状态
}