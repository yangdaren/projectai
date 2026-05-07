package com.ydr.rag.config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * API Key 认证过滤器
 * 支持两种方式传递API Key：
 * 1. Header: X-API-Key
 * 2. Header: Authorization: Bearer <api-key>
 * @author ydr
 */
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    // 预置的API Key（实际生产应从数据库读取）
    private static final Map<String, ApiKeyInfo> VALID_API_KEYS = new ConcurrentHashMap<>();

    static {
        // 初始化API Key（实际应从配置文件或数据库读取）
        VALID_API_KEYS.put("rag-api-key-2024-secure",
                new ApiKeyInfo("user1", Arrays.asList("USER")));
        VALID_API_KEYS.put("rag-admin-key-2024-secure",
                new ApiKeyInfo("admin", Arrays.asList("ADMIN", "USER")));
        VALID_API_KEYS.put("rag-reader-key-2024-secure",
                new ApiKeyInfo("reader", Arrays.asList("READER")));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 尝试从多个位置获取API Key
        String apiKey = extractApiKey(request);

        if (apiKey != null && VALID_API_KEYS.containsKey(apiKey)) {
            ApiKeyInfo apiKeyInfo = VALID_API_KEYS.get(apiKey);

            // 创建认证信息
            List<SimpleGrantedAuthority> authorities = apiKeyInfo.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(apiKeyInfo.getUsername(), null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String extractApiKey(HttpServletRequest request) {
        // 方式1: X-API-Key Header
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.isEmpty()) {
            return apiKey;
        }

        // 方式2: Authorization: Bearer <token>
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // 方式3: Query参数 ?api_key=xxx
        apiKey = request.getParameter("api_key");
        if (apiKey != null && !apiKey.isEmpty()) {
            return apiKey;
        }

        return null;
    }

    private static class ApiKeyInfo {
        private final String username;
        private final List<String> roles;

        ApiKeyInfo(String username, List<String> roles) {
            this.username = username;
            this.roles = roles;
        }

        public String getUsername() { return username; }
        public List<String> getRoles() { return roles; }
    }
}
