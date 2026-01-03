package com.GJSMZ.patent.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.DeptUserRelation;

/**
 * 部门-用户关联业务接口
 */
public interface DeptUserRelationService extends IService<DeptUserRelation> {
    // 加入部门
    boolean joinDept(Long userId, Long deptId);

    // 退出部门
    boolean quitDept(Long userId, Long deptId);
}