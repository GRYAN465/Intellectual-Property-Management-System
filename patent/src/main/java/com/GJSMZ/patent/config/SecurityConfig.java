package com.GJSMZ.patent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity // 显式启用WebSecurity，覆盖默认配置
public class SecurityConfig {

    // ===== 保留你原有核心功能：密码加密器 =====
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ===== 新增：解决跨域+Security放行规则 =====
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭CSRF（跨域必须关）
                .csrf(csrf -> csrf.disable())
                // 2. 权限配置：放行OPTIONS请求+所有接口
                .authorizeHttpRequests(auth -> auth
                        // 核心：放行所有OPTIONS预检请求（跨域关键）
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        // 放行所有接口（开发阶段，生产可按需调整）
                        .anyRequest().permitAll()
                )
                // 3. 关闭不必要的认证方式，避免拦截跨域请求
                .httpBasic(httpBasic -> httpBasic.disable()) // 关闭Basic认证
                .formLogin(form -> form.disable()) // 关闭表单登录
                .logout(logout -> logout.disable()) // 关闭注销
                .sessionManagement(session -> session.disable()) // 关闭会话管理
                // 4. 配置跨域（集成到Security，优先级最高）
                .cors(cors -> cors.configurationSource(corsConfigurationSource()));

        return http.build();
    }

    // ===== 新增：跨域配置源 =====
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 精准允许前端8080端口跨域（避免*的安全风险）
        config.setAllowedOrigins(Arrays.asList("http://localhost:8080"));
        // 允许携带Cookie/Token（前端withCredentials=true对应）
        config.setAllowCredentials(true);
        // 允许所有请求方法
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许所有请求头
        config.setAllowedHeaders(Arrays.asList("*"));
        // 预检请求有效期3600秒
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}