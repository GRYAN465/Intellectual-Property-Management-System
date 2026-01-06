package com.GJSMZ.patent.approval;


import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 策略工厂
 */
@Slf4j
@Component
public class StrategyFactory implements ApplicationContextAware {

    private static final Map<String, ApprovalStrategy> STRATEGY_REGISTRY = new ConcurrentHashMap<>();

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
        initRegistry();
    }

    /**
     * 初始化注册表
     */
    private void initRegistry() {
        Map<String, ApprovalStrategy> beans = applicationContext.getBeansOfType(ApprovalStrategy.class);

        for (ApprovalStrategy strategy : beans.values()) {
            String strategyName = strategy.getStrategyName();
            if (strategyName != null && !strategyName.trim().isEmpty()) {
                STRATEGY_REGISTRY.put(strategyName, strategy);
                log.info("注册审批策略: {} - {}", strategyName, strategy.getDescription());
            }
        }

        log.info("审批策略工厂初始化完成，共注册 {} 个策略", STRATEGY_REGISTRY.size());
    }

    /**
     * 根据角色获取策略
     */
    public static ApprovalStrategy getStrategyByRole(Integer role) {
        if (role == null) {
            throw new IllegalArgumentException("角色不能为空");
        }

        // 角色到策略的映射
        Map<Integer, String> roleToStrategyMap = Map.of(
                1, "LEADER_APPROVAL_STRATEGY",
                2, "ADMIN_APPROVAL_STRATEGY",
                0, "APPLICANT_STRATEGY"
        );

        String strategyName = roleToStrategyMap.get(role);
        if (strategyName == null) {
            log.warn("未找到角色 {} 对应的策略，使用默认策略", role);
            strategyName = "DEFAULT_APPROVAL_STRATEGY";
        }

        return getStrategy(strategyName);
    }

    /**
     * 获取策略实例
     */
    public static ApprovalStrategy getStrategy(String strategyName) {
        if (strategyName == null || strategyName.trim().isEmpty()) {
            throw new IllegalArgumentException("策略名称不能为空");
        }

        ApprovalStrategy strategy = STRATEGY_REGISTRY.get(strategyName);
        if (strategy == null) {
            log.error("未找到策略名称对应的策略: {}", strategyName);
            throw new IllegalStateException("未知的审批策略: " + strategyName);
        }

        return strategy;
    }

    /**
     * 获取所有策略
     */
    public static Map<String, ApprovalStrategy> getAllStrategies() {
        return new ConcurrentHashMap<>(STRATEGY_REGISTRY);
    }

    /**
     * 根据步骤和角色获取策略
     */
    public static ApprovalStrategy getStrategyByStepAndRole(Integer currentStep, Integer role) {
        // 可以根据步骤动态选择策略
        if (currentStep == null || role == null) {
            return getStrategyByRole(role);
        }

        // 特殊逻辑：在组长审批步骤，即使用户是管理员，也使用组长策略
        if (currentStep == 2) { // 组长审批步骤
            return getStrategyByRole(1);
        }

        return getStrategyByRole(role);
    }

    /**
     * 验证策略名称是否有效
     */
    public static boolean isValidStrategy(String strategyName) {
        return strategyName != null && STRATEGY_REGISTRY.containsKey(strategyName);
    }
}
