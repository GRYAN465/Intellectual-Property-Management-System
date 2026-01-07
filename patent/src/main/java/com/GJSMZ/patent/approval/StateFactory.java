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
 * 状态工厂
 */
@Slf4j
@Component
public class StateFactory implements ApplicationContextAware {

    private static final Map<Integer, ApprovalState> STATE_REGISTRY = new ConcurrentHashMap<>();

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
        Map<String, ApprovalState> beans = applicationContext.getBeansOfType(ApprovalState.class);

        for (ApprovalState state : beans.values()) {
            Integer stateCode = state.getStateCode();
            if (stateCode != null) {
                STATE_REGISTRY.put(stateCode, state);
                log.info("注册审批状态: {} - {}", stateCode, state.getStateName());
            }
        }

        log.info("审批状态工厂初始化完成，共注册 {} 个状态", STATE_REGISTRY.size());
    }

    /**
     * 获取状态实例
     */
    public static ApprovalState getState(Integer stateCode) {
        if (stateCode == null) {
            throw new IllegalArgumentException("状态编码不能为空");
        }

        ApprovalState state = STATE_REGISTRY.get(stateCode);
        if (state == null) {
            log.error("未找到状态编码对应的状态: {}", stateCode);
            throw new IllegalStateException("未知的审批状态编码: " + stateCode);
        }

        return state;
    }

    /**
     * 获取所有状态
     */
    public static Map<Integer, ApprovalState> getAllStates() {
        return new ConcurrentHashMap<>(STATE_REGISTRY);
    }

    /**
     * 根据申请步骤获取状态
     */
    public static ApprovalState getStateByStep(Integer currentStep) {
        // 步骤到状态的映射
        Map<Integer, Integer> stepToStateMap = Map.of(
                0, 0, // 草稿
                1, 1, // 申请中
                2, 2, // 组长审批
                3, 3, // 管理员审批
                4, 4, // 已入库
                5, 5 // 已驳回
        );

        Integer stateCode = stepToStateMap.get(currentStep);
        if (stateCode == null) {
            throw new IllegalArgumentException("无效的步骤编码: " + currentStep);
        }

        return getState(stateCode);
    }

    /**
     * 获取状态名称
     */
    public static String getStateName(Integer stateCode) {
        ApprovalState state = getState(stateCode);
        return state != null ? state.getStateName() : "未知";
    }

    /**
     * 验证状态码是否有效
     */
    public static boolean isValidState(Integer stateCode) {
        return stateCode != null && STATE_REGISTRY.containsKey(stateCode);
    }
}
