package com.GJSMZ.patent.approval.state;

import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalState;
import com.GJSMZ.patent.approval.StateFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RejectedState implements ApprovalState {
    @Override
    public Integer getStateCode() {
        return 5;
    }

    @Override
    public String getStateName() {
        return "驳回";
    }

    @Override
    public String getDescription() {
        return "驳回，请修改后重新申请。";
    }

    @Override
    public void handleApproval(ApprovalContext context, Integer action, String opinion) {
    }

    @Override
    public boolean canExecuteAction(ApprovalContext context, Integer action) {
        if (action == 3 || action == 1) { // 撤回 编辑
            // 只有申请人可以撤回
            return context.getCurrentUser().getUserId().equals(context.getApplication().getApplicantId());
        }
        return false;
    }

    @Override
    public ApprovalState getNextState(Integer action) {
        if (action == 1) { // 通过编辑
            return StateFactory.getState(2); // 组长审批
        }
        return this;
    }

    @Override
    public ApprovalState getPreviousState() {
        return null;
    }

    @Override
    public boolean isInitialState() {
        return false;
    }

    @Override
    public boolean isFinalState() {
        return false;
    }
}
