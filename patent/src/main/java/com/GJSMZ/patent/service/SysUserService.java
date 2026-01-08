package com.GJSMZ.patent.service;
import com.GJSMZ.patent.dto.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.SysUser;

import java.util.List;

public interface SysUserService extends IService<SysUser> {
    // 登录
    String login(LoginDTO dto);
    // 注册
    Boolean register(RegisterDTO dto);
    // 找回密码
    Boolean resetPassword(ResetPwdDTO dto);
    // 按账号查询用户
    SysUser getByPhoneOrEmail(String account);
    // 修改个人信息
    Boolean updateUserInfo(Long userId, UserInfoDTO dto);
    // 修改密码
    Boolean changePassword(Long userId, ChangePwdDTO dto);
    // 获取用户所属部门列表
    List<SysUser> getUserDept(Long userId);
    // 获取部门成员列表
    List<SysUser> getDeptMembers(Long deptId);
    // 获取用户对象
    SysUser getSysUser(Long userId);
    /**
     * 获取用户的主部门ID（若加入多个部门，默认取最早加入的一条）。
     */
    Long getPrimaryDeptId(Long userId);

    //查询所有管理
    List<Long> listAdminIds();
}