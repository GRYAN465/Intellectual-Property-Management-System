package com.GJSMZ.patent.approval;

import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;

/**
 * 审批策略接口
 */
public interface ApprovalStrategy {

    /**
     * 获取策略名称
     */
    String getStrategyName();

    /**
     * 获取策略描述
     */
    String getDescription();

    /**
     * 检查权限
     */
    boolean checkPermission(SysUser approver, IpApplicationSubmit application);

    /**
     * 审批前置处理
     */
    void beforeApproval(ApprovalContext context);

    /**
     * 审批后置处理
     */
    void afterApproval(ApprovalContext context);

    /**
     * 是否需要特殊处理
     */
    boolean needSpecialProcess(ApprovalContext context);

    /**
     * 特殊处理
     */
    void specialProcess(ApprovalContext context);

    /**
     * 获取支持的知识产权类型
     */
    default Integer[] getSupportedIpTypes() {
        return new Integer[]{1, 2, 3}; // 默认支持所有类型
    }

    /**
     * 是否支持该知识产权类型
     */
    default boolean supportsIpType(Integer ipType) {
        for (Integer type : getSupportedIpTypes()) {
            if (type.equals(ipType)) {
                return true;
            }
        }
        return false;
    }
}
