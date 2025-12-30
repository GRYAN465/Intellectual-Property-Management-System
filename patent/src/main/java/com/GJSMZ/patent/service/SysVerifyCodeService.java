package com.GJSMZ.patent.service;
// 接口：SysVerifyCodeService.java

import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.SysVerifyCode;
import com.GJSMZ.patent.dto.SendCodeDTO;

public interface SysVerifyCodeService extends IService<SysVerifyCode> {
    // 发送验证码
    Boolean sendCode(SendCodeDTO dto);
    // 验证验证码
    Boolean checkCode(String target, Integer type, String code);
}