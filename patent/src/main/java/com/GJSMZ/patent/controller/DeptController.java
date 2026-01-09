package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.entity.SysDept;
import com.GJSMZ.patent.service.DeptUserRelationService;
import com.GJSMZ.patent.service.SysDeptService;
import com.GJSMZ.patent.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 部门接口控制器
 */
@RestController
@RequestMapping("/api/dept")
public class DeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @Autowired
    private DeptUserRelationService deptUserRelationService;

    /**
     * 获取指定用户所属的部门列表
     * @param userId 用户ID（必填）
     * @return 该用户所属的部门列表
     */
    @GetMapping("/list")
    public Result<List<SysDept>> getDeptList(@RequestParam Long userId) { // 新增userId参数
        // 步骤1：根据用户ID查询所属部门ID列表
        List<Long> deptIds = deptUserRelationService.getDeptIdsByUserId(userId);
        // 步骤2：根据部门ID列表查询完整部门信息
        List<SysDept> userDepts = sysDeptService.listByIds(deptIds);
        return Result.success(userDepts);
    }

    /**
     * 加入部门
     * @param userId 用户ID
     * @param deptId 部门ID
     */
    @PostMapping("/join")
    public Result<Boolean> joinDept(@RequestParam Long userId, @RequestParam Long deptId) {
        boolean success = deptUserRelationService.joinDept(userId, deptId);
        return success ? Result.success(true) : Result.error("已加入该部门");
    }

    /**
     * 退出部门
     * @param userId 用户ID
     * @param deptId 部门ID
     */
    @PostMapping("/quit")
    public Result<Boolean> quitDept(@RequestParam Long userId, @RequestParam Long deptId) {
        boolean success = deptUserRelationService.quitDept(userId, deptId);
        return success ? Result.success(true) : Result.error("退出失败");
    }

    @PostMapping("/create")
    public Result<SysDept> createDept(
            @RequestParam String deptName,  // 团队名称
            @RequestParam Long createUserId // 创建人ID（当前登录用户）
            // @RequestParam(required = false) String deptDesc // 可选：部门描述
    ) {
        try {
            SysDept dept = sysDeptService.createDept(deptName, createUserId);
            return Result.success(dept);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}