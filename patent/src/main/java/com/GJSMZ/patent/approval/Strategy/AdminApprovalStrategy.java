package com.GJSMZ.patent.approval.Strategy;


import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalStrategy;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 管理员审批策略
 */
@Slf4j
@Component
public class AdminApprovalStrategy implements ApprovalStrategy {

    @Override
    public String getStrategyName() {
        return "ADMIN_APPROVAL_STRATEGY";
    }

    @Override
    public String getDescription() {
        return "管理员审批策略，处理最终审批决策";
    }

    @Autowired
    private SysUserService sysUserService;

    @Override
    public boolean checkPermission(SysUser approver, IpApplicationSubmit application) {
        if (approver.getRoleCode() != 1) {
            log.warn("用户 {} 不是管理员，无权审批", approver.getRealName());
            return false;
        }

        // 管理员通常不限制部门，有全局权限
        // 但可以检查管理员是否具有特定的审批权限
        boolean hasAdminPermission = checkAdminPermission(approver.getUserId());
        if (!hasAdminPermission) {
            log.warn("用户 {} 无管理员审批权限", approver.getRealName());
            return false;
        }

        return true;
    }

    @Override
    public void beforeApproval(ApprovalContext context) {
        log.info("管理员审批开始，申请: {}, 管理员: {}",
                context.getApplicationId(), context.getCurrentUser().getRealName());
    }

    @Override
    public void afterApproval(ApprovalContext context) {
        log.info("管理员审批完成，申请: {}, 结果: {}",
                context.getApplicationId(), context.getApprovalAction() == 1 ? "通过" : "驳回");

        // 发送管理员审批结果通知
        sendAdminNotification(context);
    }

    /**
     * 检查管理员权限
     */
    private boolean checkAdminPermission(Long userId) {
        // 这里可以添加更复杂的权限检查逻辑
        // 比如检查用户是否在管理员角色组中
        // 或者检查用户是否有特定的权限代码
        return true; // 默认返回true，实际应根据业务逻辑实现
    }


    /**
     * 发送管理员审批通知
     */
    private void sendAdminNotification(ApprovalContext context) {
        String action = context.getApprovalAction() == 1 ? "通过" : "驳回";
        IpApplicationSubmit application = context.getApplication();

        // 通知申请人
        String messageToApplicant = String.format("您的申请【%s】已由管理员%s，审批意见：%s",
                application.getIpName(),
                action,
                context.getApprovalOpinion() != null ? context.getApprovalOpinion() : "无");

        log.info("发送管理员审批通知给申请人: {}", messageToApplicant);

        // 如果通过，可能需要通知相关部门
        if (context.getApprovalAction() == 1) {
            String messageToDept = String.format("申请【%s】已由管理员%s，请相关部门跟进后续流程",
                    application.getIpName(), action);
            log.info("发送通知给相关部门: {}", messageToDept);
        }

        // 实际通知代码
        // notificationService.sendToApplicant(application.getApplicantId(), messageToApplicant);
        // if (context.getApprovalAction() == 1) {
        //     notificationService.sendToDepartment(application.getApplyDeptId(), messageToDept);
        // }
    }

}
