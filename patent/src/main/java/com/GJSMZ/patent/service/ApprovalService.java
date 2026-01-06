package com.GJSMZ.patent.service;

import com.GJSMZ.patent.approval.ApprovalResult;
import com.GJSMZ.patent.dto.ApprovalActionDTO;
import com.GJSMZ.patent.entity.SysUser;

public interface ApprovalService {
    /**
     * 提交审批
     * @param approvalActionDTO
     * @return 是否通过
     */
    public ApprovalResult approveApplication(ApprovalActionDTO approvalActionDTO, SysUser currentUser);
}
