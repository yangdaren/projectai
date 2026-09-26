package com.ydr.rag.security;


import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Utils 类
 * JWT 工具类，用于生成、验证和解析 JWT
 * @author ydr
 */
@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    /** HMAC-SHA256 要求密钥至少 256 bit */
    private static final int MIN_SECRET_LENGTH = 32;

    @Value("${rag.security.jwt-secret:}")
    private String jwtSecret;

    @Value("${rag.security.jwt-expiration:86400000}")
    private int jwtExpiration;

    private SecretKey signingKey;

    // 使用 @PostConstruct 确保密钥只初始化一次
    @javax.annotation.PostConstruct
    public void init() {
        String secret = jwtSecret == null ? "" : jwtSecret.trim();
        if (secret.length() >= MIN_SECRET_LENGTH) {
            signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            logger.info("JWT密钥已从配置加载");
        } else {
            // 未配置或长度不足时生成随机密钥，避免使用可预测的默认密钥
            signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
            logger.warn("未配置 JWT_SECRET（或长度不足 {} 字符），已生成随机密钥；"
                    + "服务重启后此前签发的 Token 全部失效，生产环境请通过环境变量 JWT_SECRET 配置",
                    MIN_SECRET_LENGTH);
        }
    }

    private SecretKey getSigningKey() {
        return signingKey;
    }

    public String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("username", username);
        return generateToken(username, claims);
    }

    public String generateToken(String username, Map<String, Object> extraClaims) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Token 过期或被篡改属于正常情况，不打 error 级别日志，也不输出 Token 内容
            logger.debug("Token验证失败: {}", e.getMessage());
            return false;
        }
    }
}
