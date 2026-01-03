package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.ChangePwdDTO;
import com.GJSMZ.patent.dto.UserInfoDTO;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 用户接口控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 修改个人信息
     * @param userId 用户ID
     * @param dto 修改参数
     */
    @PutMapping("/change-info")
    public Result<Boolean> updateUserInfo(@RequestParam Long userId, @RequestBody UserInfoDTO dto) {
        boolean success = sysUserService.updateUserInfo(userId, dto);
        return success ? Result.success(true) : Result.error("修改失败");
    }

    /**
     * 修改密码
     * @param userId 用户ID
     * @param dto 密码参数
     */
    @PostMapping("/change-pwd")
    public Result<Boolean> changePassword(@RequestParam Long userId, @RequestBody ChangePwdDTO dto) {
        boolean success = sysUserService.changePassword(userId, dto);
        if (!success) {
            return Result.error("原密码错误或新密码不一致");
        }
        return Result.success(true);
    }

    /**
     * 获取用户所属部门
     * @param userId 用户ID
     */
    @GetMapping("/dept")
    public Result<List<SysUser>> getUserDept(@RequestParam Long userId) {
        List<SysUser> depts = sysUserService.getUserDept(userId);
        return Result.success(depts);
    }

    /**
     * 获取部门成员列表
     * @param deptId 部门ID
     */
    @GetMapping("/dept/members")
    public Result<List<SysUser>> getDeptMembers(@RequestParam Long deptId) {
        List<SysUser> members = sysUserService.getDeptMembers(deptId);
        return Result.success(members);
    }
}