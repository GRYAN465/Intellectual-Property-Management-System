package com.GJSMZ.patent.approval.state;


import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalState;
import com.GJSMZ.patent.approval.StateFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


/**
 * 申请中状态
 */
@Slf4j
@Component
public class ApplyingState implements ApprovalState {

    @Override
    public Integer getStateCode() {
        return 1;
    }

    @Override
    public String getStateName() {
        return "申请中";
    }

    @Override
    public String getDescription() {
        return "申请已提交，等待组长审批";
    }

    @Override
    public void handleApproval(ApprovalContext context, Integer action, String opinion) {
        // 申请中状态主要是等待审批，本身不处理审批操作
        // 撤回操作在服务层处理
    }

    @Override
    public boolean canExecuteAction(ApprovalContext context, Integer action) {
        if (action == 3) { // 撤回
            // 只有申请人可以撤回
            return context.getCurrentUser().getUserId().equals(context.getApplication().getApplicantId());
        }
        return false;
    }

    @Override
    public ApprovalState getNextState(Integer action) {
        // 申请中自动转到组长审批
        return StateFactory.getState(2);
    }

    @Override
    public ApprovalState getPreviousState() {
        return StateFactory.getState(0); // 草稿
    }

    @Override
    public boolean isInitialState() {
        return false;
    }

    @Override
    public boolean isFinalState() {
        return false;
    }

    @Override
    public Integer[] getAllowedActions() {
        return new Integer[]{3}; // 撤回
    }
}
