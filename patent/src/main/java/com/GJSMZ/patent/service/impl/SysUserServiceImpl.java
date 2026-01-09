package com.GJSMZ.patent.service.impl;
import com.GJSMZ.patent.dto.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.mapper.SysUserMapper;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.service.SysVerifyCodeService;
import com.GJSMZ.patent.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import com.GJSMZ.patent.service.DeptUserRelationService;
import org.springframework.util.DigestUtils;
import com.GJSMZ.patent.entity.DeptUserRelation;
import java.util.stream.Collectors;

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
    @Autowired
    private DeptUserRelationService deptUserRelationService;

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
        // 1. 原密码校验
        SysUser user = getById(userId);
        Assert.notNull(user, "用户不存在");
        Assert.isTrue(passwordEncoder.matches(dto.getOldPwd(), user.getPassword()),
                "原密码错误");

        // 2. 新密码一致性
        Assert.isTrue(Objects.equals(dto.getNewPwd(), dto.getConfirmPwd()),
                "新密码与确认密码不一致");

        // 3. 落库
        user.setPassword(passwordEncoder.encode(dto.getNewPwd()));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public List<SysUser> getUserDept(Long userId) {
        // 1. 查询用户关联的部门ID
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getUserId, userId);
        List<DeptUserRelation> relations = deptUserRelationService.list(wrapper);

        // 2. 无关联部门返回空
        if (relations.isEmpty()) {
            return List.of();
        }

        // 3. 查询部门信息（本案例简化返回用户所属部门的用户列表，实际可返回部门信息）
        List<Long> deptIds = relations.stream().map(DeptUserRelation::getDeptId).collect(Collectors.toList());
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        // 此处仅为示例，实际应查询部门表返回部门信息
        return this.listByIds(deptIds);
    }

    @Override
    public List<SysUser> getDeptMembers(Long deptId) {
        // 1. 查询部门关联的用户ID
        LambdaQueryWrapper<DeptUserRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeptUserRelation::getDeptId, deptId);
        List<DeptUserRelation> relations = deptUserRelationService.list(wrapper);

        // 2. 无成员返回空
        if (relations.isEmpty()) {
            return List.of();
        }

        // 3. 查询用户信息
        List<Long> userIds = relations.stream().map(DeptUserRelation::getUserId).collect(Collectors.toList());
        return this.listByIds(userIds);
    }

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
    public SysUser getSysUser(Long userId){
        if (userId == null) return null;
        return userMapper.selectById(userId);
    }
    @Override
    public List<Long> listAdminIds() {
        // role_code: 0普通 1管理员 2组长
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUser::getStatus, 1)
                .eq(SysUser::getRoleCode, 1)
                .select(SysUser::getUserId);

        List<SysUser> admins = this.list(qw);
        if (admins == null || admins.isEmpty()) return List.of();

        return admins.stream()
                .map(SysUser::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}