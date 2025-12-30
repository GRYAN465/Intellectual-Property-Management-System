package com.GJSMZ.patent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.GJSMZ.patent.entity.SysVerifyCode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysVerifyCodeMapper extends BaseMapper<SysVerifyCode> {
    // 按目标+类型查询未过期的验证码
    SysVerifyCode selectValidCode(String target, Integer type);
}