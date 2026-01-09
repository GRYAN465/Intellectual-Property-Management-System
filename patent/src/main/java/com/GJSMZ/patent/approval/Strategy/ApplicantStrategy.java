package com.GJSMZ.patent.approval.Strategy;

import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalStrategy;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicantStrategy implements ApprovalStrategy {
    @Override
    public String getStrategyName() {
        return "APPLICANT_STRATEGY";
    }

    @Override
    public String getDescription() {
        return "申请人申请，撤销申请";
    }

    @Override
    public boolean checkPermission(SysUser approver, IpApplicationSubmit application) {
        if (approver.getRoleCode() != 0) {
            log.warn("用户 {} 不是申请人，无权撤销", approver.getRealName());
            return false;
        }
        return true;
    }

    @Override
    public void beforeApproval(ApprovalContext context) {

    }

    @Override
    public void afterApproval(ApprovalContext context) {
        sendApplicantNotification(context);
    }


    private void sendApplicantNotification(ApprovalContext context){

    }
}
