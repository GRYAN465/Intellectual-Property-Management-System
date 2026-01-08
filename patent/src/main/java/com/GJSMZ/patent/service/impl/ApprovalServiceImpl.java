package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.approval.*;
import com.GJSMZ.patent.dto.*;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.IpApprovalProcess;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.mapper.IpApprovalProcessMapper;
import com.GJSMZ.patent.mapper.SysDeptMapper;
import com.GJSMZ.patent.mapper.SysUserMapper;
import com.GJSMZ.patent.service.ApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ApprovalServiceImpl implements ApprovalService {

    @Autowired
    private IpApplicationSubmitMapper applicationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Autowired
    private IpApprovalProcessMapper approvalProcessMapper;

    @Autowired
    private IpApprovalProcessMapper processMapper;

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


    @Override
    public ApplicationApprovalProcessDTO getApprovalProcessByApplicationId(Long applicationId) {
        // 1. 查询该申请单的所有审批记录
        List<IpApprovalProcess> dbList = approvalProcessMapper.selectByApplicationId(applicationId);
        IpApplicationSubmit application = applicationMapper.selectById(applicationId);
        if (dbList.isEmpty()) {
            // 无审批记录时返回空结构（避免前端报空指针）
            ApplicationApprovalProcessDTO emptyDTO = new ApplicationApprovalProcessDTO();
            emptyDTO.setApplicationId(applicationId);
            emptyDTO.setApprovalProcessList(List.of());
            emptyDTO.setCurrentStep(0);
            emptyDTO.setLatestApprovalTime("");
            return emptyDTO;
        }

        // 2. 转换为ItemDTO并补充扩展字段
        List<ApprovalProcessItemDTO> itemDTOList = dbList.stream()
                .map(dbItem -> {
                    ApprovalProcessItemDTO itemDTO = new ApprovalProcessItemDTO();
                    // 拷贝基础字段
                    itemDTO.setProcessId(dbItem.getProcessId());
                    itemDTO.setApplicationId(dbItem.getApplicationId());
                    itemDTO.setApproverRoleCode(dbItem.getApproverRoleCode());
                    itemDTO.setApproverName(dbItem.getApproverName());
                    itemDTO.setApproverId(dbItem.getApproverId());
                    itemDTO.setApprovalAction(dbItem.getApprovalAction());
                    itemDTO.setApprovalOpinion(dbItem.getApprovalOpinion());
                    itemDTO.setApprovalTime(dbItem.getApprovalTime());
                    return itemDTO;
                })
                // 按审批时间升序排列（保证流程顺序）
                .sorted(Comparator.comparing(ApprovalProcessItemDTO::getApprovalTime))
                .collect(Collectors.toList());

        // 3. 组装汇总DTO
        ApplicationApprovalProcessDTO resultDTO = new ApplicationApprovalProcessDTO();
        resultDTO.setApplicationId(applicationId);
        resultDTO.setApprovalProcessList(itemDTOList);
        // 5. 补充最新审批时间
        ApprovalProcessItemDTO latestItem = itemDTOList.stream()
                .max(Comparator.comparing(ApprovalProcessItemDTO::getApprovalTime))
                .orElse(null);
        if (latestItem != null) {
            // 格式化日期（也可通过@JsonFormat自动处理）
            resultDTO.setLatestApprovalTime(latestItem.getApprovalTime().toString());
        } else {
            resultDTO.setLatestApprovalTime("");
        }
        //如果是驳回状态，转化成驳回的那步
        if(application.getCurrentStep()== 5) {
            if (latestItem != null && latestItem.getApproverRoleCode() == 2) {
                resultDTO.setCurrentStep(3);
            }
            resultDTO.setIsEnter(false);
        }
        return resultDTO;
    }

    public ApprovalProcessOverviewDTO getApprovalProcess(Long applicationId){
        ApprovalProcessOverviewDTO approvalProcessOverviewDTO = new ApprovalProcessOverviewDTO();
        IpApprovalProcess ipApprovalProcess2 = approvalProcessMapper.findLatestApproverRoleOne(applicationId, 2);
        IpApprovalProcess ipApprovalProcess3 = approvalProcessMapper.findLatestApproverRoleOne(applicationId, 1);
        IpApplicationSubmit ipApplicationSubmit = applicationMapper.selectById(applicationId);
        Long ApplicantId = ipApplicationSubmit.getApplicantId();
        String Applicant = sysUserMapper.selectById(ipApplicationSubmit.getApplicantId()).getRealName();
        ApprovalStepDetailDTO step0 = new ApprovalStepDetailDTO()
                .setStep(0)
                .setTime(ipApplicationSubmit.getCreateTime())
                .setApprover(Applicant)
                .setComment("")
                .setApproverId(ApplicantId);
        ApprovalStepDetailDTO step1 = new ApprovalStepDetailDTO()
                .setStep(1)
                .setTime(ipApplicationSubmit.getApplyTime())
                .setApprover(Applicant)
                .setComment("")
                .setApproverId(ApplicantId);
        List<ApprovalStepDetailDTO> list = new ArrayList<>();
        list.add(step0);
        list.add(step1);
        if (ipApprovalProcess2 != null) {
            ApprovalStepDetailDTO step2 = new ApprovalStepDetailDTO()
                    .setStep(2)
                    .setTime(ipApprovalProcess2.getApprovalTime())
                    .setApprover(ipApprovalProcess2.getApproverName())
                    .setComment(ipApprovalProcess2.getApprovalOpinion())
                    .setApproverId(ipApprovalProcess2.getApproverId());
            list.add(step2);
        }
        if (ipApprovalProcess3 != null) {
            ApprovalStepDetailDTO step3 = new ApprovalStepDetailDTO()
                    .setStep(3)
                    .setTime(ipApprovalProcess3.getApprovalTime())
                    .setApprover(ipApprovalProcess3.getApproverName())
                    .setComment(ipApprovalProcess3.getApprovalOpinion())
                    .setApproverId(ipApprovalProcess3.getApproverId());
            list.add(step3);
        }
        Integer currentstep = ipApplicationSubmit.getCurrentStep();
        boolean isRejected = false;
        if( currentstep == 5 ){
            currentstep = ipApplicationSubmit.getRejectStep();
            isRejected = true;
        }
        approvalProcessOverviewDTO.setStepDetails(list);
        approvalProcessOverviewDTO
                .setApplicationId(applicationId)
                .setCurrentStep(currentstep)
                .setIsRejected(isRejected);

        return approvalProcessOverviewDTO;
    }

    @Override
    public ApplicationDataDto getApplicationData(Long applicationId) {
        SysUser sysUser = sysUserMapper.selectById(applicationId);
        IpApplicationSubmit ipApplicationSubmit = applicationMapper.selectById(applicationId);
        Long ApplyDeptId = ipApplicationSubmit.getApplyDeptId();
        return new ApplicationDataDto()
                .setApplicantId(applicationId)
                .setIpType(ipApplicationSubmit.getIpType())
                .setIpName(ipApplicationSubmit.getIpName())
                .setApplicantName(sysUser.getRealName())
                .setApplyDeptId(ApplyDeptId)
                .setUpdateTime(ipApplicationSubmit.getUpdateTime());
//                .setApplyDeptName(sysDeptMapper.selectById(ApplyDeptId).getDeptName())
    }
}
