package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.approval.*;
import com.GJSMZ.patent.dto.ApprovalActionDTO;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.mapper.IpApprovalProcessMapper;
import com.GJSMZ.patent.service.ApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ApprovalServiceImpl implements ApprovalService {

    @Autowired
    private IpApplicationSubmitMapper applicationMapper;

    @Autowired
    private IpApprovalProcessMapper processMapper;

    @Autowired
    private StateFactory stateFactory;

    @Autowired
    private StrategyFactory strategyFactory;

    @Override
    public ApprovalResult approveApplication(ApprovalActionDTO request, SysUser currentUser) {
        // 1. 获取申请
        IpApplicationSubmit application = applicationMapper.selectById(request.getApplicationId());
        if (application == null) {
            return ApprovalResult.error("APPLICATION_NOT_FOUND", "申请不存在");
        }

        // 2. 创建审批上下文
        ApprovalContext context = ApprovalContext.builder()
                .application(application)
                .currentUser(currentUser)
                .build();

        // 3. 设置状态和策略
        ApprovalState currentState = StateFactory.getStateByStep(application.getCurrentStep());
        ApprovalStrategy currentStrategy = StrategyFactory.getStrategyByRole(currentUser.getRoleCode());

        context.setCurrentState(currentState);
        context.setCurrentStrategy(currentStrategy);

        // 4. 执行审批
        try {
            context.executeApproval(request.getApprovalAction(), request.getApprovalOpinion());
        } catch (Exception e) {
            log.error("审批执行失败", e);
            return ApprovalResult.error("APPROVAL_FAILED", e.getMessage());
        }

        // 5. 保存到数据库
        try {
            // 更新申请
            applicationMapper.updateById(context.getApplication());

            // 保存审批记录
            if (context.getCurrentProcess() != null) {
                processMapper.insert(context.getCurrentProcess());

                // 返回结果
                return ApprovalResult.success(
                        application.getApplicationId(),
                        context.getCurrentState().getStateName(),
                        context.getCurrentProcess().getProcessId()
                );
            }

            return ApprovalResult.error("SAVE_FAILED", "保存审批记录失败");

        } catch (Exception e) {
            log.error("保存审批结果失败", e);
            throw new RuntimeException("保存审批结果失败", e);
        }
    }

}
