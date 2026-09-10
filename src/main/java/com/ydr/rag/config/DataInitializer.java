package com.ydr.rag.config;

import com.ydr.rag.entity.UserEntity;
import com.ydr.rag.repository.UserRepository;
import com.ydr.rag.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 首次启动时插入默认用户
 * @author ydr
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DocumentService documentService;

    @Override
    public void run(String... args) {
        // 1. 初始化默认用户
        initDefaultUsers();

        // 2. 加载已有文档的向量数据
        documentService.loadExistingDocuments();
    }

    private void initDefaultUsers() {
        // 如果已有用户则跳过初始化
        if (userRepository.count() > 0) {
            System.out.println("数据库已有用户，跳过初始化");
            return;
        }

        System.out.println("初始化默认用户...");

        // 管理员
        userRepository.save(new UserEntity(
                "admin",
                passwordEncoder.encode("admin123"),
                "ADMIN"
        ));

        // 普通用户
        userRepository.save(new UserEntity(
                "user",
                passwordEncoder.encode("user123"),
                "USER"
        ));

        // 只读用户
        userRepository.save(new UserEntity(
                "reader",
                passwordEncoder.encode("reader123"),
                "READER"
        ));

        System.out.println("默认用户初始化完成（admin/user/reader）");
    }
}
