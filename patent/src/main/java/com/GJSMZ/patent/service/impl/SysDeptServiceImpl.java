package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.service.DeptUserRelationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysDept;
import com.GJSMZ.patent.mapper.SysDeptMapper;
import com.GJSMZ.patent.service.SysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 部门业务实现类
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {
    @Autowired
    private DeptUserRelationService deptUserRelationService;
    /**
     * 创建部门并自动将创建人加入该部门、设为负责人
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 事务保证：创建部门+关联用户原子性
    public SysDept createDept(String deptName, Long createUserId) {
        // 1. 校验部门名称是否重复（避免重复创建）
        boolean exists = lambdaQuery().eq(SysDept::getDeptName, deptName).exists();
        if (exists) {
            throw new RuntimeException("团队名称已存在，请更换名称");
        }

        // 2. 构建部门信息
        SysDept dept = new SysDept();
        dept.setDeptName(deptName);
        dept.setLeaderId(createUserId); // 创建人作为部门负责人
        dept.setStatus(1); // 默认为正常状态
        dept.setDeptNum(1); // 初始人数1（创建人）
        // dept.setDeptDesc(deptDesc); // 如果有描述字段则赋值

        // 3. 保存部门信息
        save(dept);

        // 4. 自动将创建人加入该部门（关联表插入数据）
        deptUserRelationService.joinDept(createUserId, dept.getDeptId());

        return dept;
    }
    @Override
    public Long getLeaderIdByDeptId(Long deptId) {
        // 入参校验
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