package com.GJSMZ.patent.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysVerifyCode;
import com.GJSMZ.patent.mapper.SysVerifyCodeMapper;
import com.GJSMZ.patent.service.SysVerifyCodeService;
import com.GJSMZ.patent.dto.SendCodeDTO;
import com.GJSMZ.patent.util.SmsUtil;
import com.GJSMZ.patent.util.EmailUtil;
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
        // 1. 生成6位纯数字验证码（核心：确保是6位，适配短信接口要求）
        String code = RandomUtil.randomNumbers(6);
        System.out.println("生成的6位验证码：" + code); // 调试用，可删除

        // 2. 发送验证码（根据target类型判断是短信还是邮箱）
        boolean sendSuccess = false;
        if (dto.getTarget().matches("^1[3-9]\\d{9}$")) {
            // 核心修复：仅传递手机号和验证码，模板参数由SmsUtil内部处理
            // （不再传递拼接后的文本，避免参数格式错误）
            sendSuccess = smsUtil.sendSms(dto.getTarget(), code);
        } else {
            // 邮箱发送逻辑保留原有拼接方式（邮箱无模板参数限制）
            sendSuccess = emailUtil.sendEmail(dto.getTarget(), "验证码", "您的验证码是：" + code + "，5分钟内有效");
        }

        // 3. 验证发送结果，失败则抛出异常
        Assert.isTrue(sendSuccess, "验证码发送失败");

        // 4. 保存验证码到数据库（原有逻辑，无需修改）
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