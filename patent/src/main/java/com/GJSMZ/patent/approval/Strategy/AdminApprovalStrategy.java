package com.GJSMZ.patent.approval.Strategy;


import com.GJSMZ.patent.approval.ApprovalContext;
import com.GJSMZ.patent.approval.ApprovalStrategy;
import com.GJSMZ.patent.dto.SendMessageReq;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.MessageAppService;
import com.GJSMZ.patent.service.SysDeptService;
import com.GJSMZ.patent.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 管理员审批策略
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminApprovalStrategy implements ApprovalStrategy {

    @Override
    public String getStrategyName() {
        return "ADMIN_APPROVAL_STRATEGY";
    }

    @Override
    public String getDescription() {
        return "管理员审批策略，处理最终审批决策";
    }

    private final SysDeptService sysDeptService;
    private final MessageAppService messageAppService;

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

        // ✅ 管理员审批结果：只通知 申请人 + 组长
        sendApplicantAndLeader(context);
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

    private void sendApplicantAndLeader(ApprovalContext context) {
        IpApplicationSubmit app = context.getApplication();
        if (app == null) return;

        Long applicantId = app.getApplicantId();
        Long deptId = app.getApplyDeptId();
        Long leaderId = sysDeptService.getLeaderIdByDeptId(deptId);

        // 收件人：申请人 + 组长（去重、过滤null）
        Set<Long> receiverSet = new LinkedHashSet<>();
        if (applicantId != null) receiverSet.add(applicantId);
        if (leaderId != null) receiverSet.add(leaderId);

        if (receiverSet.isEmpty()) {
            log.warn("申请人/组长都为空，无法发通知 applicationId={}", app.getApplicationId());
            return;
        }

        boolean approved = context.getApprovalAction() != null && context.getApprovalAction() == 1;
        String eventType = approved ? "EMP_ADMIN_APPROVED" : "EMP_ADMIN_REJECTED";
        String title = approved ? "管理员审批通过" : "管理员审批驳回";

        String opinion = context.getApprovalOpinion();
        if (opinion == null || opinion.trim().isEmpty()) {
            opinion = "无";
        }

        String content = String.format("申请【%s】已由管理员%s，审批意见：%s",
                app.getIpName(),
                approved ? "通过" : "驳回",
                opinion
        );

        SendMessageReq req = new SendMessageReq();
        // 幂等：同一申请同一结果，只发一次（站内会给申请人+组长各写一条 sys_message_user）
        req.setIdemKey("APPROVAL:" + app.getApplicationId() + ":" + eventType + ":ADMIN");
        req.setBizType("APPROVAL");
        req.setBizId(app.getApplicationId());
        req.setEventType(eventType);
        req.setTitle(title);
        req.setContent(content);
        req.setDeepLink("/manager?application_id=" + app.getApplicationId());
        req.setPayload(Map.of(
                "ip_name", app.getIpName() == null ? "" : app.getIpName(),
                "approver", context.getCurrentUser() == null ? "" : context.getCurrentUser().getRealName(),
                "action", approved ? "APPROVED" : "REJECTED",
                "dept_id", deptId == null ? "" : String.valueOf(deptId)
        ));
        req.setSenderId(context.getCurrentUser() == null ? 0L : context.getCurrentUser().getUserId());
        req.setPriority(2);
        req.setReceiverIds(new ArrayList<>(receiverSet));

        // ✅ 一行对接：站内入库 + 异步短信/邮箱
        messageAppService.sendAndNotify(req);
    }
}
