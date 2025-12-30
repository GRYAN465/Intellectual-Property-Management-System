package com.GJSMZ.patent.service;

// 接口：SysUserService.java
import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.dto.LoginDTO;
import com.GJSMZ.patent.dto.RegisterDTO;
import com.GJSMZ.patent.dto.ResetPwdDTO;

public interface SysUserService extends IService<SysUser> {
    // 登录
    String login(LoginDTO dto);
    // 注册
    Boolean register(RegisterDTO dto);
    // 找回密码
    Boolean resetPassword(ResetPwdDTO dto);
    // 按账号查询用户
    SysUser getByPhoneOrEmail(String account);
}