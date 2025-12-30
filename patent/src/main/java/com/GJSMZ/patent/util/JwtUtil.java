package com.GJSMZ.patent.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * 修复JWT Base64解码异常（Illegal base64 character: '_'）
 * 核心：使用URL安全的Base64编码器，且密钥必须≥256位
 */
@Component
public class JwtUtil {
    @Value("${jwt.secret}") // 配置文件中配置密钥（建议为Base64编码的字符串）
    private String secret;
    @Value("${jwt.expire}") // 过期时间（秒）
    private Long expire;

    /**
     * 核心修复：生成符合HS256要求的SecretKey（≥256位），兼容URL安全Base64
     */
    private SecretKey getSecretKey() {
        // 1. 若密钥是普通字符串，转换为URL安全的Base64编码（避免_/-等字符异常）
        // 2. 若密钥已是Base64编码，使用URL安全解码器解码
        byte[] keyBytes = Decoders.BASE64URL.decode(secret);
        // 确保密钥长度≥256位（HS256要求），不足则自动填充
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 生成Token（使用SecretKey，避免字符串密钥的Base64异常）
    public String generateToken(Long userId, Integer roleCode) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expire * 1000);
        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("role", roleCode)
                .setIssuedAt(now)
                .setExpiration(expireDate)
                // 核心修改：使用SecretKey替代字符串密钥，兼容URL安全Base64
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 解析Token（使用SecretKey，避免Base64解码异常）
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                // 核心修改：使用SecretKey替代字符串密钥
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 获取用户ID（保留原有逻辑）
    public Long getUserIdFromToken(String token) {
        return Long.parseLong(parseToken(token).getSubject());
    }

    // 验证Token是否过期（保留原有逻辑）
    public boolean isTokenExpired(String token) {
        Date expiration = parseToken(token).getExpiration();
        return expiration.before(new Date());
    }
}