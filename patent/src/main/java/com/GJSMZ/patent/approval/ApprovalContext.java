package com.GJSMZ.patent.approval;


import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.IpApprovalProcess;
import com.GJSMZ.patent.entity.SysUser;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批上下文
 * 负责管理一次审批操作的所有相关信息
 */
@Slf4j
@Data
public class ApprovalContext {

    // ========== 核心业务对象 ==========
    /** 申请ID */
    private Long applicationId;

    /** 当前待审批的申请 */
    private IpApplicationSubmit application;

    /** 当前用户（执行审批操作的用户） */
    private SysUser currentUser;

    /** 申请详细信息（专利/商标/著作权） */
    private Object applicationDetail;

    /** 审批结果 */
    private ApprovalResult result;

    // ========== 状态和策略 ==========
    /** 当前审批状态（状态模式） */
    private ApprovalState currentState;

    /** 当前审批策略（策略模式） */
    private ApprovalStrategy currentStrategy;

    // ========== 审批操作数据 ==========
    /** 审批动作：1-通过，2-驳回 */
    private Integer approvalAction;

    /** 审批意见 */
    private String approvalOpinion;

    /** 审批时间 */
    private LocalDateTime approvalTime = LocalDateTime.now();

    /** 是否批量审批 */
    private boolean batchMode = false;

    /** 批量审批序号 */
    private Integer batchIndex;

    // ========== 审批记录 ==========
    /** 本次生成的审批记录 */
    private IpApprovalProcess currentProcess;

    /** 历史审批记录 */
    private List<IpApprovalProcess> historyProcesses = new ArrayList<>();

    /** 所有审批记录（包含本次） */
    private List<IpApprovalProcess> allProcesses = new ArrayList<>();

    // ========== 系统信息 ==========
    /** IP地址 */
    private String ipAddress;

    /** 用户代理 */
    private String userAgent;

    /** 请求ID（用于日志追踪） */
    private String requestId = UUID.randomUUID().toString().replace("-", "");

    /** 开始时间（用于性能监控） */
    private LocalDateTime startTime = LocalDateTime.now();

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 执行耗时（毫秒） */
    private Long duration;

    // ========== 扩展属性 ==========
    /** 自定义属性 */
    private Map<String, Object> attributes = new HashMap<>();

    /** 审批结果 */
    //private ApprovalResult result = new ApprovalResult();

    /** 错误信息 */
    private List<String> errors = new ArrayList<>();

    /** 警告信息 */
    private List<String> warnings = new ArrayList<>();

    // ========== 构造方法 ==========
    public ApprovalContext() {
    }

    public ApprovalContext(Long applicationId, SysUser currentUser) {
        this.applicationId = applicationId;
        this.currentUser = currentUser;
    }

    public ApprovalContext(IpApplicationSubmit application, SysUser currentUser) {
        this.application = application;
        this.applicationId = application.getApplicationId();
        this.currentUser = currentUser;
    }

    // ========== 核心业务方法 ==========

    /**
     * 执行完整的审批流程
     */
    public void executeApproval(Integer action, String opinion) {
        try {
            log.info("[审批开始] 申请ID: {}, 用户: {}, 动作: {}",
                    applicationId, currentUser.getRealName(), action);

            this.approvalAction = action;
            this.approvalOpinion = opinion;

            // 1. 参数验证
            validateParameters();

            // 2. 权限检查
            checkPermission();

            // 3. 状态验证
            validateState();

            // 4. 策略前置处理
            preStrategyProcess();

            // 5. 状态转换处理
            processStateTransition();

            // 6. 创建审批记录
            createApprovalProcess();

            // 7. 策略后置处理
            postStrategyProcess();

            // 8. 更新申请状态
            updateApplication();

            // 9. 记录结果
            recordSuccess();

            log.info("[审批成功] 申请ID: {}, 新状态: {}",
                    applicationId, currentState.getStateName());

        } catch (Exception e) {
            log.error("[审批失败] 申请ID: {}, 错误: {}", applicationId, e.getMessage(), e);
            recordError(e.getMessage());
            throw e;
        } finally {
            endTime = LocalDateTime.now();
            duration = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }

    /**
     * 验证参数
     */
    private void validateParameters() {
        if (application == null) {
            throw new IllegalArgumentException("申请信息不能为空");
        }
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        if (approvalAction == null) {
            throw new IllegalArgumentException("审批动作不能为空");
        }
        if (approvalAction == 2 && (approvalOpinion == null || approvalOpinion.trim().isEmpty())) {
            throw new IllegalArgumentException("驳回操作必须填写审批意见");
        }
    }

    /**
     * 检查权限
     */
    private void checkPermission() {
        if (currentStrategy == null) {
            throw new IllegalStateException("审批策略未设置");
        }

        boolean hasPermission = currentStrategy.checkPermission(currentUser, application);
        if (!hasPermission) {
            throw new SecurityException("用户[" + currentUser.getRealName() + "]无权审批此申请");
        }
    }

    /**
     * 验证状态
     */
    private void validateState() {
        if (currentState == null) {
            throw new IllegalStateException("审批状态未设置");
        }

        boolean canExecute = currentState.canExecuteAction(this, approvalAction);
        if (!canExecute) {
            String actionName = approvalAction == 1 ? "通过" : "驳回";
            throw new IllegalStateException("当前状态[" + currentState.getStateName() +
                    "]不支持[" + actionName + "]操作");
        }
    }

    /**
     * 策略前置处理
     */
    private void preStrategyProcess() {
        if (currentStrategy != null) {
            currentStrategy.beforeApproval(this);
        }
    }

    /**
     * 状态转换处理
     */
    private void processStateTransition() {
        if (currentState != null) {
            currentState.handleApproval(this, approvalAction, approvalOpinion);

            // 获取下一个状态
            ApprovalState nextState = currentState.getNextState(approvalAction);
            if (nextState != null) {
                setCurrentState(nextState);
            }
        }
    }

    /**
     * 创建审批记录
     */
    private void createApprovalProcess() {
        currentProcess = new IpApprovalProcess();
        currentProcess.setApplicationId(applicationId);
        currentProcess.setApproverRoleCode(currentUser.getRoleCode());
        currentProcess.setApproverId(currentUser.getUserId());
        currentProcess.setApproverName(currentUser.getRealName());
        currentProcess.setApprovalAction(approvalAction);
        currentProcess.setApprovalOpinion(approvalOpinion);
        currentProcess.setApprovalTime(approvalTime);

        allProcesses.add(currentProcess);
    }

    /**
     * 策略后置处理
     */
    private void postStrategyProcess() {
        if (currentStrategy != null) {
            currentStrategy.afterApproval(this);
        }
    }

    /**
     * 更新申请状态
     */
    private void updateApplication() {
        if (currentState != null) {
            application.setCurrentStep(currentState.getStateCode());

            // 根据状态更新审批状态
            if (currentState.getStateCode() >= 4) { // 已通过
                application.setApprovalStatus(1);
            } else if (currentState.getStateCode() == 6) { // 已驳回
                application.setApprovalStatus(2);
            }

            application.setUpdateTime(LocalDateTime.now());
        }
    }

    /**
     * 记录成功
     */
    private void recordSuccess() {
        result.setSuccess(true);
        result.setMessage("审批操作执行成功");
        result.setApplicationId(applicationId);
        result.setNewState(currentState != null ? currentState.getStateName() : "未知");
    }

    /**
     * 记录错误
     */
    private void recordError(String error) {
        result.setSuccess(false);
        result.setMessage(error);
        errors.add(error);
    }

    /**
     * 添加警告
     */
    public void addWarning(String warning) {
        warnings.add(warning);
        log.warn("[审批警告] 申请ID: {}, 警告: {}", applicationId, warning);
    }

    /**
     * 添加属性
     */
    public void addAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    /**
     * 获取属性
     */
    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * 获取属性，带默认值
     */
    public Object getAttribute(String key, Object defaultValue) {
        return attributes.getOrDefault(key, defaultValue);
    }

    /**
     * 获取可用的审批动作
     */
    public List<Integer> getAvailableActions() {
        List<Integer> actions = new ArrayList<>();

        if (currentState != null) {
            if (currentState.canExecuteAction(this, 1)) {
                actions.add(1); // 通过
            }
            if (currentState.canExecuteAction(this, 2)) {
                actions.add(2); // 驳回
            }
        }

        return actions;
    }

    /**
     * 是否处于最终状态
     */
    public boolean isFinalState() {
        if (currentState == null) return false;
        int stateCode = currentState.getStateCode();
        return stateCode == 4 || stateCode == 5 || stateCode == 6; // 已通过/已归档/已驳回
    }

    /**
     * 获取审批历史
     */
    public List<IpApprovalProcess> getApprovalHistory() {
        if (!CollectionUtils.isEmpty(historyProcesses)) {
            return historyProcesses;
        }

        if (!CollectionUtils.isEmpty(allProcesses) && currentProcess != null) {
            return allProcesses.stream()
                    .filter(process -> process.getProcessId() != null &&
                            !process.getProcessId().equals(currentProcess.getProcessId()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    /**
     * 转换为DTO
     */
//    public ApprovalContextDTO toDTO() {
//        ApprovalContextDTO dto = new ApprovalContextDTO();
//        BeanUtils.copyProperties(this, dto);
//        dto.setCurrentStateName(currentState != null ? currentState.getStateName() : null);
//        dto.setCurrentStrategyName(currentStrategy != null ? currentStrategy.getStrategyName() : null);
//        dto.setAvailableActions(getAvailableActions());
//        dto.setFinalState(isFinalState());
//        dto.setDuration(duration);
//        return dto;
//    }

    /**
     * 静态构建方法
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 构建器
     */
    public static class Builder {
        private final ApprovalContext context = new ApprovalContext();

        public Builder applicationId(Long applicationId) {
            context.setApplicationId(applicationId);
            return this;
        }

        public Builder application(IpApplicationSubmit application) {
            context.setApplication(application);
            if (application != null) {
                context.setApplicationId(application.getApplicationId());
            }
            return this;
        }

        public Builder currentUser(SysUser currentUser) {
            context.setCurrentUser(currentUser);
            return this;
        }

        public Builder currentState(ApprovalState currentState) {
            context.setCurrentState(currentState);
            return this;
        }

        public Builder currentStrategy(ApprovalStrategy currentStrategy) {
            context.setCurrentStrategy(currentStrategy);
            return this;
        }

        public Builder historyProcesses(List<IpApprovalProcess> historyProcesses) {
            if (historyProcesses != null) {
                context.setHistoryProcesses(historyProcesses);
                context.getAllProcesses().addAll(historyProcesses);
            }
            return this;
        }

        public Builder ipAddress(String ipAddress) {
            context.setIpAddress(ipAddress);
            return this;
        }

        public Builder userAgent(String userAgent) {
            context.setUserAgent(userAgent);
            return this;
        }

        public Builder batchMode(boolean batchMode) {
            context.setBatchMode(batchMode);
            return this;
        }

        public Builder batchIndex(Integer batchIndex) {
            context.setBatchIndex(batchIndex);
            return this;
        }

        public ApprovalContext build() {
            return context;
        }
    }
}
