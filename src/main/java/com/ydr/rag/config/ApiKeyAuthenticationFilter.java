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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * API Key 认证过滤器
 * Key 与角色来自配置文件（rag.api-keys），支持两种传递方式：
 * 1. Header: X-API-Key
 * 2. Header: Authorization: Bearer &lt;api-key&gt;
 *
 * 注意：本类刻意不加 @Component，由 SecurityConfig 手动实例化并加入安全过滤链，
 * 否则 Spring Boot 会把它同时注册成全局 Servlet Filter
 * @author ydr
 */
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final Map<String, ApiKeyProperties.ApiKey> keyIndex;

    public ApiKeyAuthenticationFilter(ApiKeyProperties properties) {
        Map<String, ApiKeyProperties.ApiKey> index = new HashMap<>();
        for (ApiKeyProperties.ApiKey apiKey : properties.getKeys()) {
            if (apiKey.getKey() != null && !apiKey.getKey().trim().isEmpty()) {
                index.put(apiKey.getKey().trim(), apiKey);
            }
        }
        this.keyIndex = Collections.unmodifiableMap(index);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String apiKey = extractApiKey(request);
        ApiKeyProperties.ApiKey matched = apiKey == null ? null : keyIndex.get(apiKey);

        if (matched != null) {
            // principal 使用调用方名称，避免把 Key 本身写进日志
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    matched.getName(), null, toAuthorities(matched.getRoles()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> toAuthorities(String roles) {
        if (roles == null || roles.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }

    private String extractApiKey(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length()).trim();
        }

        return null;
    }
}
