package com.zhiyu.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类 - 安全增强版
 */
@Slf4j
@Component
public class JwtUtils {

    // JWT密钥最小长度要求 (256位 = 32字节)
    private static final int MIN_SECRET_LENGTH = 32;

    @Value("${jwt.secret:}")
    private String secret;

    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    @Value("${jwt.issuer:zhiyu-cloud}")
    private String issuer;

    private SecretKey secretKey;

    // 用于token版本校验，防止token被盗用后无限刷新
    private String tokenVersion = String.valueOf(System.currentTimeMillis());

    @PostConstruct
    public void init() {
        validateAndInitSecret();
    }

    /**
     * 验证并初始化密钥
     */
    private void validateAndInitSecret() {
        if (secret == null || secret.isEmpty() || secret.contains("change-in-production")) {
            // 生成安全的随机密钥用于开发环境
            log.warn("JWT密钥未配置或使用默认值，生产环境必须设置安全的密钥！");
            secret = generateSecureDefaultSecret();
        }

        // 确保密钥长度足够
        if (secret.length() < MIN_SECRET_LENGTH) {
            log.error("JWT密钥长度不足{}位，已自动扩充", MIN_SECRET_LENGTH);
            secret = String.format("%-32s", secret).replace(' ', 'X');
        }

        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        log.info("JWT工具类初始化完成");
    }

    /**
     * 生成安全的默认密钥
     */
    private String generateSecureDefaultSecret() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return bytesToHex(bytes);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * 生成JWT Token - 安全增强版
     */
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("tokenVersion", tokenVersion);
        claims.put("issuedAt", System.currentTimeMillis());
        claims.put("ip", ""); // 留空，由调用方设置

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 生成带IP绑定的Token
     */
    public String generateToken(Long userId, String username, String clientIp) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("tokenVersion", tokenVersion);
        claims.put("issuedAt", System.currentTimeMillis());
        claims.put("ip", hashIp(clientIp)); // IP哈希存储，防止泄露

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(secretKey)
                .compact();
    }

    /**
     * IP哈希处理
     */
    private String hashIp(String ip) {
        if (ip == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(ip.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            return ip.hashCode() + "";
        }
    }

    /**
     * 解析Token获取用户名
     */
    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * 解析Token获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 验证Token版本
     */
    public boolean validateTokenVersion(String token, String expectedVersion) {
        try {
            Claims claims = parseClaims(token);
            String tokenVersionClaim = claims.get("tokenVersion", String.class);
            return expectedVersion.equals(tokenVersionClaim);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证Token是否有效 - 增强版
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);

            // 检查Token版本
            String tokenVersionClaim = claims.get("tokenVersion", String.class);
            if (!this.tokenVersion.equals(tokenVersionClaim)) {
                log.warn("Token版本不匹配，可能已被强制刷新");
                return false;
            }

            // 检查是否过期
            if (claims.getExpiration().before(new Date())) {
                log.warn("Token已过期");
                return false;
            }

            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token已过期");
        } catch (MalformedJwtException e) {
            log.warn("JWT Token格式错误");
        } catch (SecurityException e) {
            log.warn("JWT Token签名验证失败，可能被篡改");
        } catch (JwtException e) {
            log.warn("JWT Token验证失败: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 验证Token是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 解析Token - 不验证签名，用于提取基本信息
     */
    public Claims parseClaimsWithoutVerification(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            log.warn("Token解析失败");
            return null;
        }
    }

    /**
     * 私有方法：解析Claims
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取当前Token版本
     */
    public String getTokenVersion() {
        return tokenVersion;
    }

    /**
     * 使所有现有Token失效（密码修改后调用）
     */
    public void invalidateAllTokens() {
        this.tokenVersion = String.valueOf(System.currentTimeMillis());
        log.warn("所有JWT Token已失效，新Token将使用新版本");
    }
}
