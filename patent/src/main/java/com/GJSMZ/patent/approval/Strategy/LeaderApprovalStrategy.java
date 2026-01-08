package com.GJSMZ.patent.approval.Strategy;


import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalStrategy;
import com.GJSMZ.patent.dto.SendMessageReq;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.MessageAppService;
import com.GJSMZ.patent.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 组长审批策略
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeaderApprovalStrategy implements ApprovalStrategy {

    private final MessageAppService messageAppService; // 统一发送入口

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

        // 检查申请是否完整
        checkApplicationCompleteness(context);
    }

    @Override
    public void afterApproval(ApprovalContext context) {
        log.info("组长审批完成，申请: {}, 结果: {}",
                context.getApplicationId(), context.getApprovalAction() == 1 ? "通过" : "驳回");
        // 发送通知
        sendNotification(context);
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
        IpApplicationSubmit app = context.getApplication();
        Long applicantId = app.getApplicantId();
        if (applicantId == null) {
            log.warn("申请人为空，无法发送通知 applicationId={}", app.getApplicationId());
            return;
        }

        boolean approved = context.getApprovalAction() != null && context.getApprovalAction() == 1;

        String eventType = approved ? "EMP_LEADER_APPROVED" : "EMP_LEADER_REJECTED";
        String title = approved ? "组长审批通过" : "组长审批驳回";

        String content = String.format("您的申请【%s】已被组长%s%s",
                app.getIpName(),
                approved ? "通过" : "驳回",
                (context.getApprovalOpinion() != null && !context.getApprovalOpinion().trim().isEmpty())
                        ? "，意见：" + context.getApprovalOpinion()
                        : ""
        );

        SendMessageReq req = new SendMessageReq();
        // idemKey：建议稳定、可幂等（同一申请同一阶段同一结果只发一次）
        req.setIdemKey("APPROVAL:" + app.getApplicationId() + ":" + eventType + ":LEADER");
        req.setBizType("APPROVAL");
        req.setBizId(app.getApplicationId());
        req.setEventType(eventType);
        req.setTitle(title);
        req.setContent(content);

        // deepLink：按你前端路由习惯给
        req.setDeepLink("/manager?application_id=" + app.getApplicationId());

        // payload：可放一些扩展信息，前端需要就取
        req.setPayload(java.util.Map.of(
                "ip_name", app.getIpName() == null ? "" : app.getIpName(),
                "approver", context.getCurrentUser() == null ? "" : context.getCurrentUser().getRealName(),
                "action", approved ? "APPROVED" : "REJECTED"
        ));

        req.setSenderId(context.getCurrentUser() == null ? 0L : context.getCurrentUser().getUserId());
        req.setPriority(2);
        req.setReceiverIds(java.util.List.of(applicantId));

        // ✅ 一行对接：站内入库 + 异步短信/邮箱
        messageAppService.sendAndNotify(req);
    }

}
