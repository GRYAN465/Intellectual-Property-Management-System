package com.GJSMZ.patent.service.impl;
// 实现类：SysUserServiceImpl.java
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.SysUserMapper;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.service.SysVerifyCodeService;
import com.GJSMZ.patent.dto.LoginDTO;
import com.GJSMZ.patent.dto.RegisterDTO;
import com.GJSMZ.patent.dto.ResetPwdDTO;
import com.GJSMZ.patent.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysVerifyCodeService codeService;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder; // 密码加密器（要配置Bean）
    @Autowired
    private JwtUtil jwtUtil; // JWT工具类

    @Override
    public String login(LoginDTO dto) {
        // 1. 查询用户
        SysUser user = userMapper.selectByPhoneOrEmail(dto.getAccount());
        Assert.notNull(user, "账号不存在");
        Assert.isTrue(Objects.equals(user.getStatus(), 1), "账号已禁用");
        // 2. 验证密码
        Assert.isTrue(passwordEncoder.matches(dto.getPassword(), user.getPassword()), "密码错误");
        // 3. 生成JWT
        return jwtUtil.generateToken(user.getUserId(), user.getRoleCode());
    }

    @Override
    public Boolean register(RegisterDTO dto) {
        // 1. 验证密码一致性
        Assert.isTrue(Objects.equals(dto.getPassword(), dto.getConfirmPwd()), "两次密码不一致");
        // 2. 验证验证码
        Assert.isTrue(codeService.checkCode(dto.getAccount(), 1, dto.getCode()), "验证码错误或已过期");
        // 3. 检查账号是否已存在
        Assert.isNull(getByPhoneOrEmail(dto.getAccount()), "账号已被注册");
        // 4. 创建用户
        SysUser user = new SysUser();
        if (dto.getAccount().matches("^1[3-9]\\d{9}$")) {
            user.setPhone(dto.getAccount());
        } else {
            user.setEmail(dto.getAccount());
        }
        user.setRealName("新用户"); // 可让前端传，这里默认
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        user.setRoleCode(0);
        user.setCreateTime(LocalDateTime.now());
        // 5. 保存用户
        return save(user);
    }

    @Override
    public Boolean resetPassword(ResetPwdDTO dto) {
        // 1. 验证密码一致性
        Assert.isTrue(Objects.equals(dto.getNewPwd(), dto.getConfirmPwd()), "两次密码不一致");
        // 2. 验证验证码
        Assert.isTrue(codeService.checkCode(dto.getAccount(), 2, dto.getCode()), "验证码错误或已过期");
        // 3. 查询用户
        SysUser user = getByPhoneOrEmail(dto.getAccount());
        Assert.notNull(user, "账号不存在");
        // 4. 更新密码
        user.setPassword(passwordEncoder.encode(dto.getNewPwd()));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public SysUser getByPhoneOrEmail(String account) {
        return userMapper.selectByPhoneOrEmail(account);
    }
}