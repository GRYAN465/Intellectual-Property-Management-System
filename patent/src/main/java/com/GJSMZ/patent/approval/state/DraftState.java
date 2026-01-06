package com.GJSMZ.patent.approval.state;

import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalState;
import com.GJSMZ.patent.approval.StateFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 草稿状态
 */
@Slf4j
@Component
public class DraftState implements ApprovalState {

    @Override
    public Integer getStateCode() {
        return 0;
    }

    @Override
    public String getStateName() {
        return "草稿";
    }

    @Override
    public String getDescription() {
        return "申请草稿，可编辑和删除";
    }

    @Override
    public void handleApproval(ApprovalContext context, Integer action, String opinion) {
        if (action == 1) { // 提交
            log.info("申请 {} 从草稿状态提交", context.getApplicationId());
            // 提交操作已由服务层处理
        } else {
            throw new IllegalArgumentException("草稿状态不支持操作: " + action);
        }
    }

    @Override
    public boolean canExecuteAction(ApprovalContext context, Integer action) {
        // 只有申请人可以提交草稿
        if (action == 1) { // 提交
            return context.getCurrentUser().getUserId().equals(context.getApplication().getApplicantId());
        }
        return false;
    }

    @Override
    public ApprovalState getNextState(Integer action) {
        if (action == 1) { // 提交
            return StateFactory.getState(1); // 转为申请中
        }
        return this;
    }

    @Override
    public ApprovalState getPreviousState() {
        return null; // 草稿没有前一个状态
    }

    @Override
    public boolean isInitialState() {
        return true;
    }

    @Override
    public boolean isFinalState() {
        return false;
    }

    @Override
    public Integer[] getAllowedActions() {
        return new Integer[]{1}; // 提交
    }

    @Override
    public String[] getRequiredRoles() {
        return new String[]{"APPLICANT"};
    }
}