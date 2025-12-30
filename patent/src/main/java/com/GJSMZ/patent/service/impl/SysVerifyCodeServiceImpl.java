package com.GJSMZ.patent.service.impl;

// 实现类：SysVerifyCodeServiceImpl.java
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysVerifyCode;
import com.GJSMZ.patent.mapper.SysVerifyCodeMapper;
import com.GJSMZ.patent.service.SysVerifyCodeService;
import com.GJSMZ.patent.dto.SendCodeDTO;
import com.GJSMZ.patent.utils.SmsUtil; // 短信工具类（可自行实现）
import com.GJSMZ.patent.utils.EmailUtil; // 邮箱工具类（可自行实现）
import cn.hutool.core.util.RandomUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

@Service
public class SysVerifyCodeServiceImpl extends ServiceImpl<SysVerifyCodeMapper, SysVerifyCode> implements SysVerifyCodeService {

    @Autowired
    private SysVerifyCodeMapper codeMapper;
    @Autowired
    private SmsUtil smsUtil;
    @Autowired
    private EmailUtil emailUtil;

    @Override
    public Boolean sendCode(SendCodeDTO dto) {
        // 1. 生成6位验证码
        String code = RandomUtil.randomNumbers(6);
        // 2. 发送验证码（根据target类型判断是短信还是邮箱）
        boolean sendSuccess = false;
        if (dto.getTarget().matches("^1[3-9]\\d{9}$")) {
            sendSuccess = smsUtil.sendSms(dto.getTarget(), "您的验证码是：" + code + "，5分钟内有效");
        } else {
            sendSuccess = emailUtil.sendEmail(dto.getTarget(), "验证码", "您的验证码是：" + code + "，5分钟内有效");
        }
        Assert.isTrue(sendSuccess, "验证码发送失败");
        // 3. 保存验证码到数据库
        SysVerifyCode verifyCode = new SysVerifyCode();
        verifyCode.setTarget(dto.getTarget());
        verifyCode.setCode(code);
        verifyCode.setType(dto.getType());
        verifyCode.setExpireTime(LocalDateTime.now().plusMinutes(5));
        verifyCode.setCreateTime(LocalDateTime.now());
        return save(verifyCode);
    }

    @Override
    public Boolean checkCode(String target, Integer type, String code) {
        // 查询未过期的验证码
        SysVerifyCode verifyCode = codeMapper.selectValidCode(target, type);
        if (verifyCode == null) {
            return false;
        }
        // 验证验证码
        return verifyCode.getCode().equals(code);
    }
}