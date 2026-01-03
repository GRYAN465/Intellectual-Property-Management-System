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
     * 获取所有部门列表
     */
    @GetMapping("/list")
    public Result<List<SysDept>> getDeptList() {
        List<SysDept> depts = sysDeptService.list();
        return Result.success(depts);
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
}