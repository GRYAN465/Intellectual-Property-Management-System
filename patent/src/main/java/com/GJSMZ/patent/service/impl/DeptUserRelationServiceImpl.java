package com.GJSMZ.patent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.DeptUserRelation;
import com.GJSMZ.patent.mapper.DeptUserRelationMapper;
import com.GJSMZ.patent.service.DeptUserRelationService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * 部门-用户关联业务实现类
 */
@Service
public class DeptUserRelationServiceImpl extends ServiceImpl<DeptUserRelationMapper, DeptUserRelation> implements DeptUserRelationService {

    @Override
    public boolean joinDept(Long userId, Long deptId) {
        // 1. 校验是否已关联
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getUserId, userId)
                .eq(DeptUserRelation::getDeptId, deptId);
        if (this.count(wrapper) > 0) {
            return false; // 已加入
        }

        // 2. 新增关联
        DeptUserRelation relation = new DeptUserRelation();
        relation.setUserId(userId);
        relation.setDeptId(deptId);
        relation.setCreateTime(LocalDateTime.now());
        return this.save(relation);
    }

    @Override
    public boolean quitDept(Long userId, Long deptId) {
        // 删除关联
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getUserId, userId)
                .eq(DeptUserRelation::getDeptId, deptId);
        return this.remove(wrapper);
    }
}