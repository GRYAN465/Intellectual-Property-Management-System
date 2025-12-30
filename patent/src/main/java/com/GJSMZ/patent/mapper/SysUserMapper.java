package com.GJSMZ.patent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.GJSMZ.patent.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 按手机号/邮箱查询用户
    SysUser selectByPhoneOrEmail(String account);
}