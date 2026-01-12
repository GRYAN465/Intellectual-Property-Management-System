package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.service.DeptUserRelationService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysDept;
import com.GJSMZ.patent.mapper.SysDeptMapper;
import com.GJSMZ.patent.service.SysDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collections;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门业务实现类
 */
@Slf4j // 新增日志注解，便于排查
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {
    @Autowired
    private DeptUserRelationService deptUserRelationService;

    /**
     * 核心修复：重写listByIds方法，拦截空列表，避免生成IN()错误SQL
     */
    @Override
    public List<SysDept> listByIds(Collection<? extends Serializable> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return Collections.emptyList();
        }
        // 可选：过滤非Long类型的ID（避免传入无效类型）
        List<Long> validIds = idList.stream()
                .filter(id -> id instanceof Long)
                .map(id -> (Long) id)
                .collect(Collectors.toList());
        return super.listByIds(validIds);
    }

    /**
     * 创建部门并自动将创建人加入该部门、设为负责人（原有逻辑不变）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysDept createDept(String deptName, Long createUserId) {
        // 1. 补充入参校验（新增，增强健壮性）
        if (deptName == null || deptName.trim().isEmpty()) {
            throw new RuntimeException("团队名称不能为空");
        }
        if (createUserId == null || createUserId <= 0) {
            throw new RuntimeException("创建人ID不合法");
        }
        deptName = deptName.trim();

        // 2. 校验部门名称是否重复
        boolean exists = lambdaQuery().eq(SysDept::getDeptName, deptName).exists();
        if (exists) {
            throw new RuntimeException("团队名称已存在，请更换名称");
        }

        // 3. 构建部门信息
        SysDept dept = new SysDept();
        dept.setDeptName(deptName);
        dept.setLeaderId(createUserId);
        dept.setStatus(1);
        dept.setDeptNum(1);

        // 4. 保存部门信息
        save(dept);

        // 5. 自动将创建人加入该部门
        deptUserRelationService.joinDept(createUserId, dept.getDeptId());

        return dept;
    }

    /**
     * 根据部门ID查询负责人ID（原有逻辑不变）
     */
    @Override
    public Long getLeaderIdByDeptId(Long deptId) {
        if (deptId == null || deptId <= 0) {
            return null;
        }
        SysDept dept = this.getById(deptId);
        if (dept == null) {
            return null;
        }
        return dept.getLeaderId();
    }
}