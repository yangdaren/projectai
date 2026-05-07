package com.ydr.rag.controller;

import com.ydr.rag.security.JwtUtils;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证相关控制器
 * @author ydr
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        // 这里简化处理，实际应该使用AuthenticationManager
        // 生产环境建议注入AuthenticationManager并进行密码验证

        // 简单验证（实际应该从数据库读取）
        if ("admin".equals(loginRequest.getUsername()) && "admin123".equals(loginRequest.getPassword())) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", "ADMIN");
            claims.put("username", loginRequest.getUsername());

            String token = jwtUtils.generateToken(loginRequest.getUsername(), claims);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("type", "Bearer");
            response.put("username", loginRequest.getUsername());
            response.put("role", "ADMIN");

            return ResponseEntity.ok(response);
        } else if ("user".equals(loginRequest.getUsername()) && "user123".equals(loginRequest.getPassword())) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", "USER");
            claims.put("username", loginRequest.getUsername());

            String token = jwtUtils.generateToken(loginRequest.getUsername(), claims);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("type", "Bearer");
            response.put("username", loginRequest.getUsername());
            response.put("role", "USER");

            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(401).body(new HashMap<String, Object>() {{
            put("error", "用户名或密码错误");
        }});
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

//        public String getUsername() { return username; }
//        public void setUsername(String username) { this.username = username; }
//        public String getPassword() { return password; }
//        public void setPassword(String password) { this.password = password; }
    }
}
