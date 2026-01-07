package com.GJSMZ.patent.approval;


/**
 * 审批状态接口
 */
public interface ApprovalState {

    /**
     * 获取状态编码
     */
    Integer getStateCode();

    /**
     * 获取状态名称
     */
    String getStateName();

    /**
     * 获取状态描述
     */
    String getDescription();

    /**
     * 处理审批操作
     * @param context 审批上下文
     * @param action 审批动作：1-通过，2-驳回
     * @param opinion 审批意见
     */
    void handleApproval(ApprovalContext context, Integer action, String opinion);

    /**
     * 检查是否可执行该操作
     * @param context 审批上下文
     * @param action 审批动作
     * @return 是否可执行
     */
    boolean canExecuteAction(ApprovalContext context, Integer action);

    /**
     * 获取下一步状态
     * @param action 审批动作
     * @return 下一步状态
     */
    ApprovalState getNextState(Integer action);

    /**
     * 获取前一个状态
     * @return 前一个状态
     */
    ApprovalState getPreviousState();

    /**
     * 是否是初始状态
     */
    boolean isInitialState();

    /**
     * 是否是终态
     */
    boolean isFinalState();

    /**
     * 获取允许的操作列表
     */
    default Integer[] getAllowedActions() {
        return new Integer[]{};
    }

    /**
     * 获取角色要求
     */
    default String[] getRequiredRoles() {
        return new String[]{};
    }
}