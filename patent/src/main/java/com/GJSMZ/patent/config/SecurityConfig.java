//密码加密器配置
package com.GJSMZ.patent.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.context.NullSecurityContextRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 核心：彻底关闭所有认证相关拦截
        http
                // 1. 关闭CSRF（POST/GET都放行）
                .csrf(csrf -> csrf.disable())
                // 2. 关闭HTTP Basic认证（避免弹框）
                .httpBasic(basic -> basic.disable())
                // 3. 关闭表单登录（移除默认登录页）
                .formLogin(form -> form.disable())
                // 4. 关闭会话（无状态，避免会话认证干扰）
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 5. 禁用安全上下文仓库（避免匿名上下文被拦截）
                .securityContext(context -> context.securityContextRepository(new NullSecurityContextRepository()))
                // 6. 重置异常处理：匿名请求直接放行，不返回401
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            // 强制设置响应状态为200，允许匿名请求通过
                            response.setStatus(200);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("[]"); // 无数据时返回空数组，适配接口返回类型
                        })
                )
                // 7. 所有请求无条件放行（优先级最高）
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/ip-documents/search").permitAll()
                        .anyRequest().permitAll()
                );

        return http.build();
    }
    /**
     * 【必加】6.x 需显式提供 UserDetailsService 实例，否则启动报错
     * 测试阶段返回空实现，生产需替换为真实用户认证逻辑
     */
    @Bean
    public org.springframework.security.core.userdetails.UserDetailsService userDetailsService() {
        return username -> { throw new org.springframework.security.core.userdetails.UsernameNotFoundException(username); };
    }
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}