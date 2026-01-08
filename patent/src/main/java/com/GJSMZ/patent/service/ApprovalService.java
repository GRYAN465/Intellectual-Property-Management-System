package com.GJSMZ.patent.service;

import com.GJSMZ.patent.approval.ApprovalResult;
import com.GJSMZ.patent.dto.ApplicationApprovalProcessDTO;
import com.GJSMZ.patent.dto.ApprovalActionDTO;
import com.GJSMZ.patent.dto.ApprovalProcessOverviewDTO;
import com.GJSMZ.patent.dto.ApplicationDataDto;
import com.GJSMZ.patent.entity.SysUser;

public interface ApprovalService {
    /**
     * 提交审批
     * @param approvalActionDTO
     * @return 是否通过
     */
    public ApprovalResult approveApplication(ApprovalActionDTO approvalActionDTO, SysUser currentUser);

    /**
     * 根据申请单ID查询审批流程并组装DTO
     */
    public ApplicationApprovalProcessDTO getApprovalProcessByApplicationId(Long applicationId);

    /**
     * 得到所有详细审批流程
     * @param applicationId
     * @return
     */
    public ApprovalProcessOverviewDTO getApprovalProcess(Long applicationId);

    /**
     * 得到申请信息
     * @param applicationId
     * @return
     */
    public ApplicationDataDto getApplicationData(Long applicationId);
}
