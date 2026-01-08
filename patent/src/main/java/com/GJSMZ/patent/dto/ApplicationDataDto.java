package com.GJSMZ.patent.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
@Data
@Accessors(chain = true)
public class ApplicationDataDto {
    /** 知识产权类型，1-专利，2-商标，3-著作权 */
    private Integer ipType;

    /** 知识产权名称 */
    private String ipName;

    /** 申请人ID */
    private Long applicantId;

    /** 申请部门ID */
    private Long applyDeptId;

    private String applicantName;

    private String applyDeptName;

    private LocalDateTime updateTime;
}
