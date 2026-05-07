package com.ydr.rag.controller;

import com.ydr.rag.model.AskRequest;
import com.ydr.rag.model.AskResponse;
import com.ydr.rag.model.DocumentInfo;
import com.ydr.rag.service.DocumentService;
import com.ydr.rag.service.RAGService;
import com.ydr.rag.service.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = "*")
public class RAGController {

    @Autowired
    private RAGService ragService;

    @Autowired
    private DocumentService documentService;

    /**
     * 问答接口 - 需要认证
     */
    @PostMapping("/ask")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'READER')")
    public ResponseEntity<AskResponse> ask(@RequestBody AskRequest request) {
        long startTime = System.currentTimeMillis();

        // 获取当前用户信息（可用于审计）
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        try {
            String answer = ragService.ask(
                    request.getQuestion(),
                    request.getDocumentId(),
                    request.getTopK()
            );

            List<VectorStore.SearchResult> results = ragService.retrieve(
                    request.getQuestion(),
                    request.getDocumentId(),
                    request.getTopK()
            );

            List<AskResponse.RetrievedChunk> chunks = results.stream()
                    .map(r -> new AskResponse.RetrievedChunk(
                            r.getText(), r.getScore(), r.getDocumentId()))
                    .collect(Collectors.toList());

            long elapsed = System.currentTimeMillis() - startTime;

            // 记录审计日志（可选）
            System.out.printf("[AUDIT] User: %s, Question: %s, Elapsed: %dms%n",
                    username, request.getQuestion(), elapsed);

            return ResponseEntity.ok(AskResponse.success(
                    request.getQuestion(), answer, chunks, elapsed));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(AskResponse.error(request.getQuestion(), e.getMessage()));
        }
    }

    /**
     * 上传文档 - 需要ADMIN角色
     */
    @PostMapping("/documents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("请选择文件");
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest().body("仅支持PDF文件");
            }

            DocumentInfo info = documentService.uploadDocument(file);
            return ResponseEntity.ok(info);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取文档列表 - USER及以上可访问
     */
    @GetMapping("/documents")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'READER')")
    public ResponseEntity<List<DocumentInfo>> listDocuments() {
        return ResponseEntity.ok(documentService.listDocuments());
    }

    /**
     * 删除文档 - 仅ADMIN
     */
    @DeleteMapping("/documents/{documentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteDocument(@PathVariable String documentId) {
        boolean deleted = documentService.deleteDocument(documentId);
        if (deleted) {
            return ResponseEntity.ok("删除成功");
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * 公开的健康检查 - 无需认证
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("RAG Service is running");
    }

    /**
     * 获取当前用户信息 - 需要认证
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(new HashMap<String, Object>() {{
            put("username", auth.getName());
            put("authenticated", auth.isAuthenticated());
            put("authorities", auth.getAuthorities());
        }});
    }

    /**
     * 管理员专用 - 系统统计
     */
    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAdminStats() {
        // 返回系统统计信息
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDocuments", documentService.listDocuments().size());
        stats.put("serverTime", System.currentTimeMillis());
        stats.put("apiVersion", "1.0.0");
        return ResponseEntity.ok(stats);
    }
}