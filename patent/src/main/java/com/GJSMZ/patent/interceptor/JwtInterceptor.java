package com.GJSMZ.patent.interceptor;
import com.GJSMZ.patent.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取Token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(401);
            response.getWriter().write("请先登录");
            return false;
        }
        token = token.substring(7); // 去掉"Bearer "前缀
        // 2. 验证Token
        try {
            if (jwtUtil.isTokenExpired(token)) {
                response.setStatus(401);
                response.getWriter().write("登录已过期");
                return false;
            }
            // 3. 将用户ID存入请求属性（后续业务可用）
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
            return true;
        } catch (Exception e) {
            response.setStatus(401);
            response.getWriter().write("Token无效");
            return false;
        }
    }
}