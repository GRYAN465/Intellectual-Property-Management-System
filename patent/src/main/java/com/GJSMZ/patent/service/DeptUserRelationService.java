package com.GJSMZ.patent.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.DeptUserRelation;

import java.util.List;

/**
 * 部门-用户关联业务接口
 */
public interface DeptUserRelationService extends IService<DeptUserRelation> {
    // 加入部门
    boolean joinDept(Long userId, Long deptId);
    // 根据用户ID查询所属部门ID列表
    List<Long> getDeptIdsByUserId(Long userId);
    // 退出部门
    boolean quitDept(Long userId, Long deptId);
}