package com.GJSMZ.patent.entity;

import java.util.Date;

/**
 * 续费模块的列表/详情视图对象：
 * - 数据来源：ip_patent / ip_trademark + ip_application_submit + sys_user + sys_dept（联合查询）
 * - 不是单表实体
 */
public class IpRenewItem {
    private Long ipId;            // application_id
    private String ipName;
    private Integer ipType;       // 1=PATENT, 2=TRADEMARK
    private Long applicantId;
    private Long applyDeptId;
    private Date expirationTime;  // expire_date

    private String deptName;
    private String applicantName;

    private String sourceType;    // PATENT / TRADEMARK

    public Long getIpId() {
        return ipId;
    }

    public void setIpId(Long ipId) {
        this.ipId = ipId;
    }

    public String getIpName() {
        return ipName;
    }

    public void setIpName(String ipName) {
        this.ipName = ipName;
    }

    public Integer getIpType() {
        return ipType;
    }

    public void setIpType(Integer ipType) {
        this.ipType = ipType;
    }

    public Long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Long applicantId) {
        this.applicantId = applicantId;
    }

    public Long getApplyDeptId() {
        return applyDeptId;
    }

    public void setApplyDeptId(Long applyDeptId) {
        this.applyDeptId = applyDeptId;
    }

    public Date getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(Date expirationTime) {
        this.expirationTime = expirationTime;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
}

