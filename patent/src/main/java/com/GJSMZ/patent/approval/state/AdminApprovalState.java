package com.GJSMZ.patent.approval.state;


import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalState;
import com.GJSMZ.patent.approval.StateFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 管理员审批状态
 */
@Slf4j
@Component
public class AdminApprovalState implements ApprovalState {

    @Override
    public Integer getStateCode() {
        return 3;  // 管理员审批步骤
    }

    @Override
    public String getStateName() {
        return "管理员审批";
    }

    @Override
    public String getDescription() {
        return "管理员最终审批中";
    }

    @Override
    public void handleApproval(ApprovalContext context, Integer action, String opinion) {
        log.info("管理员审批申请: {}, 动作: {}, 意见: {}",
                context.getApplicationId(), action, opinion);

        if (action == 1) { // 通过
            log.info("管理员通过申请: {}", context.getApplicationId());

            // 管理员通过后，可能需要记录特殊信息
            context.addAttribute("finalApprovedByAdmin", true);
            context.addAttribute("adminApprovalTime", System.currentTimeMillis());

        } else if (action == 2) { // 驳回
            log.info("管理员驳回申请: {}, 原因: {}", context.getApplicationId(), opinion);

            // 管理员驳回的特殊处理
            context.addAttribute("rejectReason", opinion);
            context.addAttribute("rejectByAdmin", true);
            context.addAttribute("adminRejectTime", System.currentTimeMillis());
        }
    }

    @Override
    public boolean canExecuteAction(ApprovalContext context, Integer action) {
        if (action == 1 || action == 2) { // 通过或驳回
            // 必须是管理员角色
            // 假设管理员角色码为2，您可以根据实际数据库中的角色编码调整
            if (context.getCurrentUser().getRoleCode() != 2) {
                log.warn("用户 {} 不是管理员，无权审批", context.getCurrentUser().getRealName());
                return false;
            }

            // 管理员可以审批所有部门的申请，无需检查部门
            // 但可以检查其他权限，如是否在管理员组等

            return true;
        }
        return false;
    }

    @Override
    public ApprovalState getNextState(Integer action) {
        if (action == 1) { // 通过
            return StateFactory.getState(4); // 已通过
        } else if (action == 2) { // 驳回
            return StateFactory.getState(5); // 已驳回
        }
        return this;
    }

    @Override
    public ApprovalState getPreviousState() {
        return StateFactory.getState(2); // 组长审批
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
        return new String[]{"ADMIN"};
    }
}
