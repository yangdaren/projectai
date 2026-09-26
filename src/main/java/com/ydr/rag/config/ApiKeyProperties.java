package com.ydr.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * API Key 认证配置（对应 application.yml 中的 rag.api-keys）
 * Key 统一放在配置文件里管理，避免硬编码进代码
 * @author ydr
 */
@Component
@ConfigurationProperties(prefix = "rag.api-keys")
public class ApiKeyProperties {

    /** 是否启用 API Key 认证 */
    private boolean enabled = false;

    /** 允许的 API Key 列表 */
    private List<ApiKey> keys = new ArrayList<>();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public List<ApiKey> getKeys() { return keys; }
    public void setKeys(List<ApiKey> keys) { this.keys = keys == null ? new ArrayList<>() : keys; }

    /**
     * 单个 API Key 配置
     */
    public static class ApiKey {

        /** Key 字符串 */
        private String key;

        /** 调用方名称，会出现在审计日志中（不要把 Key 本身写进日志） */
        private String name = "api-client";

        /** 角色列表，逗号分隔，如 ADMIN,USER */
        private String roles = "USER";

        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getRoles() { return roles; }
        public void setRoles(String roles) { this.roles = roles; }
    }
}
