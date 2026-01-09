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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 组长审批策略
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeaderApprovalStrategy implements ApprovalStrategy {
    @Autowired
    private final MessageAppService messageAppService; // 统一发送入口

    @Override
    public String getStrategyName() {
        return "LEADER_APPROVAL_STRATEGY";
    }

    @Override
    public String getDescription() {
        return "组长审批策略，处理同部门申请的审批";
    }
    @Autowired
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
        // 1) 给申请人发“组长通过/驳回”结果通知
        sendApplicantNotification(context);

        // 2) 如果组长通过：给管理员发“管理员待审批”
        if (context.getApprovalAction() != null && context.getApprovalAction() == 1) {
            sendAdminTodo(context);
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
     * 发送申请人通知（组长审批结果）
     */
    private void sendApplicantNotification(ApprovalContext context) {
        IpApplicationSubmit app = context.getApplication();
        if (app == null) return;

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
        // 幂等：同一申请+同一事件 不重复插入 sys_message
        req.setIdemKey("APPROVAL:" + app.getApplicationId() + ":" + eventType + ":LEADER");
        req.setBizType("APPROVAL");
        req.setBizId(app.getApplicationId());
        req.setEventType(eventType);
        req.setTitle(title);
        req.setContent(content);
        req.setDeepLink("/manager?application_id=" + app.getApplicationId());
        req.setPayload(Map.of(
                "ip_name", app.getIpName() == null ? "" : app.getIpName(),
                "approver", context.getCurrentUser() == null ? "" : context.getCurrentUser().getRealName(),
                "action", approved ? "APPROVED" : "REJECTED"
        ));
        req.setSenderId(context.getCurrentUser() == null ? 0L : context.getCurrentUser().getUserId());
        req.setPriority(2);
        req.setReceiverIds(List.of(applicantId));

        messageAppService.sendAndNotify(req);
    }

    /**
     * 组长审批通过后：给管理员发送待审批
     */
    private void sendAdminTodo(ApprovalContext context) {
        IpApplicationSubmit app = context.getApplication();
        if (app == null) return;

        List<Long> adminIds = sysUserService.listAdminIds(); // ✅ 你需要在 SysUserServiceImpl 里实现
        if (adminIds == null || adminIds.isEmpty()) {
            log.warn("未找到管理员(role_code=1)，跳过 ADMIN_TODO 通知 applicationId={}", app.getApplicationId());
            return;
        }

        SendMessageReq req = new SendMessageReq();
        req.setIdemKey("APPROVAL:" + app.getApplicationId() + ":ADMIN_TODO"); // 幂等：同一申请只发一次管理员待办
        req.setBizType("APPROVAL");
        req.setBizId(app.getApplicationId());
        req.setEventType("ADMIN_TODO");
        req.setTitle("管理员待审批");
        req.setContent("申请【" + (app.getIpName() == null ? "" : app.getIpName()) + "】已通过组长审批，请继续审批");
        req.setDeepLink("/manager?application_id=" + app.getApplicationId());
        req.setPayload(Map.of(
                "ip_name", app.getIpName() == null ? "" : app.getIpName(),
                "from", "LEADER"
        ));
        req.setSenderId(context.getCurrentUser() == null ? 0L : context.getCurrentUser().getUserId());
        req.setPriority(2);
        req.setReceiverIds(adminIds);

        messageAppService.sendAndNotify(req);
    }
}