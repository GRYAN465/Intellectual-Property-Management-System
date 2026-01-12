package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.ChangePwdDTO;
import com.GJSMZ.patent.dto.UserInfoDTO;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    @PutMapping("/change-info")
    public Result<Boolean> updateUserInfo(@RequestParam Long userId, @RequestBody UserInfoDTO dto) {
        boolean success = sysUserService.updateUserInfo(userId, dto);
        return success ? Result.success(true) : Result.error("修改失败");
    }

    @PostMapping("/change-pwd")
    public Result<Boolean> changePassword(@RequestParam Long userId, @RequestBody ChangePwdDTO dto) {
        boolean success = sysUserService.changePassword(userId, dto);
        if (!success) {
            return Result.error("原密码错误或新密码不一致");
        }
        return Result.success(true);
    }

    @GetMapping("/dept")
    public Result<List<SysUser>> getUserDept(@RequestParam(required = false) Long userId) {
        if (userId == null || userId <= 0) {
            return Result.success(Collections.emptyList());
        }
        List<SysUser> depts = sysUserService.getUserDept(userId);
        return Result.success(depts);
    }

    @GetMapping("/dept/members")
    public Result<List<SysUser>> getDeptMembers(@RequestParam(required = false) Long deptId) {
        if (deptId == null || deptId <= 0) {
            return Result.success(Collections.emptyList());
        }
        List<SysUser> members = sysUserService.getDeptMembers(deptId);
        return Result.success(members);
    }
}