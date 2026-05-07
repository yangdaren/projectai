package com.ydr.rag.service;

import com.ydr.rag.config.RAGConfig;
import com.ydr.rag.model.DocumentInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DocumentService  文档服务
 * 提供文档上传、处理、存储和检索功能
 * @author ydr
 */
@Service
public class DocumentService {

    @Autowired
    private RAGConfig config;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private PDFChunker pdfChunker;

    @Autowired
    private EmbeddingService embeddingService;

    // 文档元信息存储
    private final Map<String, DocumentInfo> documentInfoMap = new ConcurrentHashMap<>();

    /**
     * 上传并处理PDF文档
     */
    public DocumentInfo uploadDocument(MultipartFile file) throws Exception {
        String documentId = UUID.randomUUID().toString();
        String fileName = file.getOriginalFilename();
        long fileSize = file.getSize();

        // 1. 解析PDF
        try (InputStream is = file.getInputStream()) {
            String fullText = pdfChunker.extractTextFromPDF(is);
            List<String> chunks = pdfChunker.splitIntoChunks(fullText, config.getChunkSize());

            if (chunks.isEmpty()) {
                throw new Exception("PDF未提取到任何文本");
            }

            // 2. 向量化
            List<float[]> vectors = embeddingService.batchTextToVector(chunks);

            // 3. 存储到向量库
            vectorStore.addDocument(documentId, chunks, vectors);

            // 4. 记录元信息
            DocumentInfo info = new DocumentInfo(documentId, fileName, chunks.size(), fileSize);
            documentInfoMap.put(documentId, info);

            return info;
        }
    }

    /**
     * 获取所有文档列表
     */
    public List<DocumentInfo> listDocuments() {
        return new ArrayList<>(documentInfoMap.values());
    }

    /**
     * 获取单个文档信息
     */
    public DocumentInfo getDocument(String documentId) {
        return documentInfoMap.get(documentId);
    }

    /**
     * 删除文档
     */
    public boolean deleteDocument(String documentId) {
        if (vectorStore.hasDocument(documentId)) {
            vectorStore.deleteDocument(documentId);
            documentInfoMap.remove(documentId);
            return true;
        }
        return false;
    }

    /**
     * 初始化：加载已有文档
     */
    public void loadExistingDocuments() {
        vectorStore.setStoragePath(config.getStoragePath());
        // 这里可以从磁盘扫描已有文档ID并加载
    }
}
