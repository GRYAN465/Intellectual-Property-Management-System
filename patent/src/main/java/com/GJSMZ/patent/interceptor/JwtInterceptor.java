package com.GJSMZ.patent.interceptor;
import com.GJSMZ.patent.util.JwtUtil;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.Map;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 关键1：设置响应为JSON格式，避免前端解析失败
        response.setContentType("application/json;charset=UTF-8");

        // 1. 获取Token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("msg", "请先登录");
            response.getWriter().write(JSONUtil.toJsonStr(result)); // 返回JSON
            return false;
        }
        token = token.substring(7); // 去掉"Bearer "前缀

        // 2. 验证Token
        try {
            if (jwtUtil.isTokenExpired(token)) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 401);
                result.put("msg", "登录已过期");
                response.getWriter().write(JSONUtil.toJsonStr(result));
                return false;
            }
            // 3. 将用户ID存入请求属性（你的原有逻辑，核心正确）
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
            return true;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("msg", "Token无效：" + e.getMessage());
            response.getWriter().write(JSONUtil.toJsonStr(result));
            return false;
        }
    }
}