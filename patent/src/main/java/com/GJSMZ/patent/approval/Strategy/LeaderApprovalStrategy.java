package com.GJSMZ.patent.approval.Strategy;


import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalStrategy;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 组长审批策略
 */
@Slf4j
@Component
public class LeaderApprovalStrategy implements ApprovalStrategy {

    @Override
    public String getStrategyName() {
        return "LEADER_APPROVAL_STRATEGY";
    }

    @Override
    public String getDescription() {
        return "组长审批策略，处理同部门申请的审批";
    }

    private SysUserService sysUserService;
    @Override
    public boolean checkPermission(SysUser approver, IpApplicationSubmit application) {
        if (approver.getRoleCode() != 2) {
            log.warn("用户 {} 不是组长，无权审批", approver.getRealName());
            return false;
        }

//        Long approverDeptId = sysUserService.getPrimaryDeptId(approver.getUserId());
//        Long applicationDeptId = application.getApplyDeptId();
//
//        if (approverDeptId == null || applicationDeptId == null) {
//            log.warn("部门信息不完整，审批人部门: {}, 申请部门: {}",
//                    approverDeptId, applicationDeptId);
//            return false;
//        }
//
//        boolean sameDept = approverDeptId.equals(applicationDeptId);
//        if (!sameDept) {
//            log.warn("用户 {} 与申请 {} 部门不匹配",
//                    approver.getRealName(), application.getApplicationId());
//        }

        return true;
    }

    @Override
    public void beforeApproval(ApprovalContext context) {
        log.info("组长审批开始，申请: {}, 组长: {}",
                context.getApplicationId(), context.getCurrentUser().getRealName());

        // 可以添加组长审批前的特殊逻辑
        context.addAttribute("leaderApprovalStartTime", System.currentTimeMillis());
        // 检查申请是否完整
        checkApplicationCompleteness(context);
    }

    @Override
    public void afterApproval(ApprovalContext context) {
        log.info("组长审批完成，申请: {}, 结果: {}",
                context.getApplicationId(), context.getApprovalAction() == 1 ? "通过" : "驳回");

        // 记录审批时间
        context.addAttribute("leaderApprovalEndTime", System.currentTimeMillis());

        // 发送通知
        sendNotification(context);
    }

    @Override
    public boolean needSpecialProcess(ApprovalContext context) {
        // 专利类型可能需要特殊处理
        Integer ipType = context.getApplication().getIpType();
        return ipType != null && ipType == 1; // 专利
    }

    @Override
    public void specialProcess(ApprovalContext context) {
        if (needSpecialProcess(context)) {
            log.info("执行组长对专利的特殊处理，申请: {}", context.getApplicationId());
            // 专利的特殊处理逻辑
        }
    }

    /**
     * 检查申请完整性
     */
    private void checkApplicationCompleteness(ApprovalContext context) {
        IpApplicationSubmit application = context.getApplication();

        if (application.getIpName() == null || application.getIpName().trim().isEmpty()) {
            context.addWarning("知识产权名称为空");
        }

        if (application.getApplicantId() == null) {
            context.addWarning("申请人ID为空");
        }
    }

    /**
     * 发送通知
     */
    private void sendNotification(ApprovalContext context) {
        // 这里实现通知发送逻辑
        // 例如：发送邮件、站内信、钉钉消息等

        String action = context.getApprovalAction() == 1 ? "通过" : "驳回";
        String message = String.format("您的申请【%s】已被组长%s，审批意见：%s",
                context.getApplication().getIpName(),
                action,
                context.getApprovalOpinion() != null ? context.getApprovalOpinion() : "无");

        log.info("发送通知: {}", message);

        // 实际通知代码
        // notificationService.send(context.getApplication().getApplicantId(), message);
    }
}
