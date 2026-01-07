package com.GJSMZ.patent.approval.state;

import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalState;
import com.GJSMZ.patent.approval.StateFactory;
import com.GJSMZ.patent.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 组长审批状态
 */
@Slf4j
@Component
public class LeaderApprovalState implements ApprovalState {

    @Override
    public Integer getStateCode() {
        return 2;
    }

    @Override
    public String getStateName() {
        return "组长审批";
    }

    @Override
    public String getDescription() {
        return "组长审批中";
    }

    private SysUserService sysUserService;

    @Override
    public void handleApproval(ApprovalContext context, Integer action, String opinion) {
        log.info("组长审批申请: {}, 动作: {}, 意见: {}",
                context.getApplicationId(), action, opinion);

        if (action == 1) { // 通过
            log.info("组长通过申请: {}", context.getApplicationId());
        } else if (action == 2) { // 驳回
            log.info("组长驳回申请: {}, 原因: {}", context.getApplicationId(), opinion);

            // 可以添加额外的驳回处理逻辑
            context.addAttribute("rejectReason", opinion);
            context.addAttribute("rejectByLeader", true);
        }
    }

    @Override
    public boolean canExecuteAction(ApprovalContext context, Integer action) {

        if (action == 1 || action == 2) { // 通过或驳回
            // 必须是组长
            if (context.getCurrentUser().getRoleCode() != 2) {
                return false;
            }

            // 必须同部门
//            Long userDeptId = sysUserService.getPrimaryDeptId(context.getCurrentUser().getUserId());
//            Long appDeptId = context.getApplication().getApplyDeptId();
//            return userDeptId != null && userDeptId.equals(appDeptId);
            return true;
        }
        return false;
    }

    @Override
    public ApprovalState getNextState(Integer action) {
        if (action == 1) { // 通过
            return StateFactory.getState(3); // 管理员审批
        } else if (action == 2) { // 驳回
            return StateFactory.getState(5); // 已驳回
        }
        return this;
    }

    @Override
    public ApprovalState getPreviousState() {
        return StateFactory.getState(1); // 申请中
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
        return new Integer[]{1, 2}; // 通过、驳回
    }

    @Override
    public String[] getRequiredRoles() {
        return new String[]{"LEADER"};
    }
}
