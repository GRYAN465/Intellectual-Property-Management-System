package com.GJSMZ.patent.controller;
import com.GJSMZ.patent.entity.SysUser;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.service.SysVerifyCodeService;
import com.GJSMZ.patent.dto.LoginDTO;
import com.GJSMZ.patent.dto.RegisterDTO;
import com.GJSMZ.patent.dto.ResetPwdDTO;
import com.GJSMZ.patent.dto.SendCodeDTO;
import com.aliyun.credentials.utils.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService userService;
    @Autowired
    private SysVerifyCodeService codeService;

    // 登录接口
    @PostMapping("/login")
    public Map<String, Object> login(@Validated @RequestBody LoginDTO dto) {
        // 额外增加账号格式校验（防止NoSQL注入字符）
        if (!isValidAccount(dto.getAccount())) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("msg", "账号包含非法字符");
            return error;
        }
        String token = userService.login(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "登录成功");
        result.put("data", token);
        return result;
    }

    // 禁止包含 NoSQL 注入关键字和脚本字符
    private boolean isValidAccount(String account) {
        if (StringUtils.isEmpty(account)) {
            return false;
        }
        // 注入关键字黑名单
        String[] illegalKeywords = {"$ne", "$eq", "$gt", "$lt", "$in", "<script>", "</script>", "'", "\"", "="};
        for (String keyword : illegalKeywords) {
            if (account.contains(keyword)) {
                return false;
            }
        }
        return true;
    }


    @GetMapping("/user-info")
    public Map<String, Object> getUserInfo(HttpServletRequest request) {
        // 从请求属性中获取用户ID
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.getById(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "success");
        // 返回用户信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", user.getUserId());
        userInfo.put("status", user.getStatus() );
        userInfo.put("name", user.getRealName());
        userInfo.put("role", user.getRoleCode() == 1 ? "admin" : "normal");
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("position", user.getPosition());
        if(user.getRoleCode()==0) {
            userInfo.put("role","normal");
        }else if(user.getRoleCode()==1) {
            userInfo.put("role","admin");
        }else if(user.getRoleCode()==2) {
            userInfo.put("role","leader");
        }
        if (user.getGender() == null) {
            userInfo.put("gender", "未知");
        } else if (user.getGender() == 1) {
            userInfo.put("gender", "男");
        } else if (user.getGender() == 2) {
            userInfo.put("gender", "女");
        } else {
            userInfo.put("gender", "未知");
        };
        userInfo.put("createTime", user.getCreateTime());
        result.put("data", userInfo);
        return result;
    }

    // 注册接口
    @PostMapping("/register")
    public Map<String, Object> register(@Validated @RequestBody RegisterDTO dto) {
        boolean success = userService.register(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("msg", success ? "注册成功" : "注册失败");
        return result;
    }

    // 发送验证码接口
    @PostMapping("/send-code")
    public Map<String, Object> sendCode(@Validated @RequestBody SendCodeDTO dto) {
        boolean success = codeService.sendCode(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("msg", success ? "验证码发送成功" : "验证码发送失败");
        return result;
    }

    // 找回密码接口
    @PostMapping("/reset-pwd")
    public Map<String, Object> resetPwd(@Validated @RequestBody ResetPwdDTO dto) {
        boolean success = userService.resetPassword(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("msg", success ? "密码重置成功" : "密码重置失败");
        return result;
    }
}
