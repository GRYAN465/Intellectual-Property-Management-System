package com.GJSMZ.patent.approval.state;

import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StorageState implements ApprovalState {
    @Override
    public Integer getStateCode() {
        return 4;
    }

    @Override
    public String getStateName() {
        return "已入库";
    }

    @Override
    public String getDescription() {
        return "已入库";
    }

    @Override
    public void handleApproval(ApprovalContext context, Integer action, String opinion) {

    }

    @Override
    public boolean canExecuteAction(ApprovalContext context, Integer action) {
        return false;
    }

    @Override
    public ApprovalState getNextState(Integer action) {
        return null;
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
        return true;
    }
}
