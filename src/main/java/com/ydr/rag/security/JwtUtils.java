package com.ydr.rag.security;


import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Base64;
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

    @Value("${rag.security.jwt-secret:}")
    private String jwtSecret;

    @Value("${rag.security.jwt-expiration:86400000}")
    private int jwtExpiration;

    private SecretKey signingKey;

    // 使用 @PostConstruct 确保密钥只初始化一次
    @javax.annotation.PostConstruct
    public void init() {
        logger.info("=== JWT密钥初始化开始 ===");
        logger.info("配置的jwtSecret: {}", jwtSecret != null && !jwtSecret.isEmpty() ? "[已配置] 长度: " + jwtSecret.length() : "[未配置]");
        logger.info("配置的jwtExpiration: {}", jwtExpiration);
        
        if (jwtSecret != null && !jwtSecret.isEmpty() && jwtSecret.length() >= 32) {
            signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            logger.info("✓ JWT密钥已成功配置，使用配置文件中的密钥");
            logger.info("密钥Hash: {}", Integer.toHexString(signingKey.hashCode()));
        } else {
            // 如果没有配置，生成一个固定的随机密钥（仅用于开发环境）
            signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
            logger.error("⚠️ 未配置JWT密钥或密钥长度不足(<32)，使用随机密钥！");
            logger.error("这会导致重启后所有已发放的token失效！");
            logger.error("请在application.yml中配置: rag.security.jwt-secret (至少32字符)");
        }
        logger.info("=== JWT密钥初始化完成 ===");
    }

    private SecretKey getSigningKey() {
        return signingKey;
    }

    public String generateToken(String username, String role) {
        logger.debug("生成Token - username: {}, role: {}, 密钥Hash: {}", username, role, signingKey.hashCode());
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("username", username);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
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
            logger.debug("验证Token - 密钥Hash: {}", signingKey.hashCode());
            logger.debug("Token前100字符: {}", token != null && token.length() > 100 ? token.substring(0, 100) + "..." : token);
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            logger.debug("Token验证成功");
            return true;
        } catch (JwtException e) {
            logger.error("Token验证失败 - JWT异常: {}", e.getMessage());
            logger.error("当前密钥Hash: {}", Integer.toHexString(signingKey.hashCode()));
            return false;
        } catch (IllegalArgumentException e) {
            logger.error("Token验证失败 - 参数异常: {}", e.getMessage());
            return false;
        }
    }
}
