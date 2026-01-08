package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.approval.ApprovalResult;
import com.GJSMZ.patent.dto.ApprovalActionDTO;
import com.GJSMZ.patent.dto.ApprovalProcessOverviewDTO;
import com.GJSMZ.patent.dto.ApplicationDataDto;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.mapper.SysUserMapper;
import com.GJSMZ.patent.service.ApprovalService;
import com.GJSMZ.patent.util.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 审批流程控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/approval")
public class ApprovalProcessController {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private IpApplicationSubmitMapper ipApplicationSubmitMapper;

    /**
     * 将草稿状态的申请提交审批
     * @param applicationId
     * @param currentUser
     * @return
     */
    @PostMapping("/submit/{applicationId}")
    public Result<Long> submitApplication(
        @PathVariable Long applicationId,
        @RequestAttribute SysUser currentUser) {

        log.info("提交申请，申请ID: {}, 用户: {}", applicationId, currentUser.getRealName());

        try {
//            approvalService.(applicationId, currentUser);

            return Result.success(applicationId);

        } catch (Exception e) {
            log.error("提交申请失败，申请ID: {}", applicationId, e);
            return Result.error(e.getMessage());
        }
    }
    //对申请进行审批操作（通过/驳回）
    @PostMapping("/action")
    public Result<Boolean> executeApproval(
             @Valid @RequestBody ApprovalActionDTO dto) {
        SysUser user = sysUserMapper.selectById(dto.getApproverId());
        log.info("执行审批，申请ID:{} , 用户: {}, 动作: {}",
                dto.getApplicationId(),user.getRealName(),dto.getApprovalAction());
        try {
            ApprovalResult result = approvalService.approveApplication(dto, user);

            if (result.isSuccess()) {
                return Result.success(true);
            } else {
                return Result.error(result.getMessage());
            }
        } catch (Exception e) {
            log.error("审批操作失败，申请ID: {}", dto.getApplicationId(), e);
            return Result.error(e.getMessage());
        }
    }

    //得到审批流程信息
    @GetMapping("/get/{applicationId}")
    public Result<ApprovalProcessOverviewDTO> getApproval(@PathVariable Long applicationId)  {
        try {
            ApprovalProcessOverviewDTO dto = approvalService.getApprovalProcess(applicationId);
            return Result.success(dto);
        } catch (Exception e) {
            return Result.error("查询审批流程失败：" + e.getMessage());
        }
    }

    //得到申请信息信息
    @GetMapping("/getdetail/{applicationId}")
    public Result<ApplicationDataDto> getApplication(@PathVariable Long applicationId)  {
        try {
            ApplicationDataDto dto = approvalService.getApplicationData(applicationId);
            return Result.success(dto);
        } catch (Exception e) {
            return Result.error("查询申请信息失败：" + e.getMessage());
        }
    }

    //删除申请信息信息
    @GetMapping("/delete/{applicationId}")
    public Result<ApplicationDataDto> deleteApplication(@PathVariable Long applicationId)  {
        try {
            ipApplicationSubmitMapper.deleteById(applicationId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除申请信息失败：" + e.getMessage());
        }
    }

}


