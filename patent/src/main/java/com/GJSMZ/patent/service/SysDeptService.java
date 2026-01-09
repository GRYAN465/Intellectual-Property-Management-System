package com.GJSMZ.patent.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.SysDept;

/**
 * 部门业务接口
 */
public interface SysDeptService extends IService<SysDept> {
    /**
     * 通过部门ID查询部门负责人用户ID
     * @param deptId 部门ID
     * @return 部门负责人用户ID
     */
    public Long getLeaderIdByDeptId(Long deptId);

    /**
     * 创建新部门（团队）
     * @param deptName 部门名称
     * @param createUserId 创建人ID（同时作为部门负责人）
     * @return 创建后的部门信息
     */
    SysDept createDept(String deptName, Long createUserId);
}