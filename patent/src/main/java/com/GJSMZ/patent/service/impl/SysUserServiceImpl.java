package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.DeptUserRelation;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.SysUserMapper;
import com.GJSMZ.patent.service.DeptUserRelationService;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.service.SysVerifyCodeService;
import com.GJSMZ.patent.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysVerifyCodeService codeService;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private DeptUserRelationService deptUserRelationService;

    // ------------------- 原有方法（完全不变） -------------------
    @Override
    public String login(LoginDTO dto) {
        SysUser user = userMapper.selectByPhoneOrEmail(dto.getAccount());
        Assert.notNull(user, "账号不存在");
        Assert.isTrue(Objects.equals(user.getStatus(), 1), "账号已禁用");
        Assert.isTrue(passwordEncoder.matches(dto.getPassword(), user.getPassword()), "密码错误");
        return jwtUtil.generateToken(user.getUserId(), user.getRoleCode());
    }

    @Override
    public Boolean register(RegisterDTO dto) {
        Assert.isTrue(Objects.equals(dto.getPassword(), dto.getConfirmPwd()), "两次密码不一致");
        Assert.isTrue(codeService.checkCode(dto.getAccount(), 1, dto.getCode()), "验证码错误或已过期");
        Assert.isNull(getByPhoneOrEmail(dto.getAccount()), "账号已被注册");
        SysUser user = new SysUser();
        if (dto.getAccount().matches("^1[3-9]\\d{9}$")) {
            user.setPhone(dto.getAccount());
        } else {
            user.setEmail(dto.getAccount());
        }
        user.setRealName("新用户");
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        user.setRoleCode(0);
        user.setCreateTime(LocalDateTime.now());
        return save(user);
    }

    @Override
    public Boolean resetPassword(ResetPwdDTO dto) {
        Assert.isTrue(Objects.equals(dto.getNewPwd(), dto.getConfirmPwd()), "两次密码不一致");
        Assert.isTrue(codeService.checkCode(dto.getAccount(), 2, dto.getCode()), "验证码错误或已过期");
        SysUser user = getByPhoneOrEmail(dto.getAccount());
        Assert.notNull(user, "账号不存在");
        user.setPassword(passwordEncoder.encode(dto.getNewPwd()));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public SysUser getByPhoneOrEmail(String account) {
        return userMapper.selectByPhoneOrEmail(account);
    }

    @Override
    public Boolean updateUserInfo(Long userId, UserInfoDTO dto) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setPosition(dto.getPosition());
        user.setGender(dto.getGender());
        return this.updateById(user);
    }

    @Override
    public Boolean changePassword(Long userId, ChangePwdDTO dto) {
        SysUser user = getById(userId);
        Assert.notNull(user, "用户不存在");
        Assert.isTrue(passwordEncoder.matches(dto.getOldPwd(), user.getPassword()), "原密码错误");
        Assert.isTrue(Objects.equals(dto.getNewPwd(), dto.getConfirmPwd()), "新密码与确认密码不一致");
        user.setPassword(passwordEncoder.encode(dto.getNewPwd()));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    // ------------------- 仅修复getUserDept（解决空值问题） -------------------
    @Override
    public List<SysUser> getUserDept(Long userId) {
        // 1. 前置空值校验：userId为null/负数直接返回空列表（核心：避免无效查询）
        if (userId == null || userId <= 0) {
            log.warn("查询用户所属部门失败，用户ID不合法：{}", userId);
            return Collections.emptyList();
        }

        // 2. 查询用户关联的部门ID
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getUserId, userId);
        List<DeptUserRelation> relations = deptUserRelationService.list(wrapper);

        // 3. 无关联部门返回空列表（避免后续IN()错误）
        if (CollectionUtils.isEmpty(relations)) {
            log.info("用户{}暂无所属部门", userId);
            return Collections.emptyList();
        }

        // 4. 提取部门ID并过滤无效值（null/负数，避免拼接无效ID）
        List<Long> deptIds = relations.stream()
                .map(DeptUserRelation::getDeptId)
                .filter(deptId -> deptId != null && deptId > 0)
                .collect(Collectors.toList());

        // 5. 双重保障：部门ID为空返回空列表（彻底避免IN()）
        if (CollectionUtils.isEmpty(deptIds)) {
            return Collections.emptyList();
        }

        // 6. 保留原有逻辑：用部门ID查用户表（兼容返回SysUser）
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.in(SysUser::getUserId, deptIds); // 替换listByIds，语义更清晰
        return this.list(userWrapper);
    }

    // ------------------- 修复getDeptMembers（同步解决空值问题） -------------------
    @Override
    public List<SysUser> getDeptMembers(Long deptId) {
        // 1. 前置空值校验：deptId为null/负数直接返回空列表
        if (deptId == null || deptId <= 0) {
            log.warn("查询部门成员失败，部门ID不合法：{}", deptId);
            return Collections.emptyList();
        }

        // 2. 查询部门关联的用户ID
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getDeptId, deptId);
        List<DeptUserRelation> relations = deptUserRelationService.list(wrapper);

        // 3. 无成员返回空列表
        if (CollectionUtils.isEmpty(relations)) {
            log.info("部门{}暂无成员", deptId);
            return Collections.emptyList();
        }

        // 4. 提取用户ID并过滤无效值
        List<Long> userIds = relations.stream()
                .map(DeptUserRelation::getUserId)
                .filter(userId -> userId != null && userId > 0)
                .collect(Collectors.toList());

        // 5. 双重保障：用户ID为空返回空列表
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyList();
        }

        // 6. 查询用户信息（此时userIds非空，无IN()错误）
        return this.listByIds(userIds);
    }

    // ------------------- 原有方法（小幅优化空判断） -------------------
    @Override
    public Long getPrimaryDeptId(Long userId) {
        if (userId == null) return null;
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getUserId, userId)
                .orderByAsc(DeptUserRelation::getCreateTime)
                .last("LIMIT 1");
        DeptUserRelation relation = deptUserRelationService.getOne(wrapper);
        return relation == null ? null : relation.getDeptId();
    }

    @Override
    public SysUser getSysUser(Long userId) {
        if (userId == null) return null;
        return userMapper.selectById(userId);
    }

    @Override
    public List<Long> listAdminIds() {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUser::getStatus, 1)
                .eq(SysUser::getRoleCode, 1)
                .select(SysUser::getUserId);

        List<SysUser> admins = this.list(qw);
        if (CollectionUtils.isEmpty(admins)) return Collections.emptyList();

        return admins.stream()
                .map(SysUser::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}