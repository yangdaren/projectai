package com.ydr.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * RAG问答启动类
 * @author ydr
 */
@SpringBootApplication
public class RAGApplication {
    public static void main(String[] args) {
        SpringApplication.run(RAGApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("RAG问答系统已启动！");
        System.out.println("API文档: http://localhost:8080/api/rag/health");
        System.out.println("========================================\n");
    }
}
