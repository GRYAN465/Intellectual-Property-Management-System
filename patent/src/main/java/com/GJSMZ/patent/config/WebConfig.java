//JWT 拦截器配置
package com.GJSMZ.patent.config;
import com.GJSMZ.patent.interceptor.JwtInterceptor; // 后续创建拦截器
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 拦截所有请求，排除登录/注册/发送验证码接口
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/auth/login", "/auth/register", "/auth/send-code", "/auth/reset-pwd", "/api/ip-documents/search"
                ,"/api/ManagerShow/coreStats","/api/ManagerShow/yearList","/api/ManagerShow/annualReport","/api/UserShow/userStats", "/api/UserShow/userApplyList"
                ,"/api/UserShow/userRenewList","/api/UserShow/pendingPatents", "/api/ip/detail/**"); // 临时放行详情接口
    }
}