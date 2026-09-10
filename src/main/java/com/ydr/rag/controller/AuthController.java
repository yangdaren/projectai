package com.ydr.rag.controller;

import com.ydr.rag.entity.UserEntity;
import com.ydr.rag.repository.UserRepository;
import com.ydr.rag.security.JwtUtils;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证相关控制器
 * 登录验证改为从数据库查询用户
 * @author ydr
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        // 从数据库查询用户
        UserEntity user = userRepository.findByUsername(loginRequest.getUsername())
                .orElse(null);

        // 验证密码
        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body(new HashMap<String, Object>() {{
                put("error", "用户名或密码错误");
            }});
        }

        // 检查用户是否启用
        if (!user.isEnabled()) {
            return ResponseEntity.status(403).body(new HashMap<String, Object>() {{
                put("error", "账号已被禁用");
            }});
        }

        // 生成Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        claims.put("username", user.getUsername());

        String token = jwtUtils.generateToken(user.getUsername(), claims);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("type", "Bearer");
        response.put("username", user.getUsername());
        response.put("role", user.getRole());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // JWT是无状态的，客户端需要自己移除token
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new HashMap<String, Object>() {{
            put("message", "登出成功");
        }});
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verify() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return ResponseEntity.ok(new HashMap<String, Object>() {{
                put("authenticated", true);
                put("username", auth.getName());
                put("authorities", auth.getAuthorities());
            }});
        }
        return ResponseEntity.status(401).body(new HashMap<String, Object>() {{
            put("authenticated", false);
        }});
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
