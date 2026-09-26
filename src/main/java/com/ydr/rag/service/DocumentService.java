package com.ydr.rag.service;

import com.ydr.rag.config.RAGConfig;
import com.ydr.rag.entity.DocumentInfoEntity;
import com.ydr.rag.model.DocumentInfo;
import com.ydr.rag.repository.DocumentInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DocumentService  文档服务
 * 提供文档上传、处理、存储和检索功能
 * 文档元信息持久化到数据库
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

    @Autowired
    private DocumentInfoRepository documentInfoRepository;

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

            // 4. 持久化元信息到数据库
            DocumentInfoEntity entity = new DocumentInfoEntity(documentId, fileName, chunks.size(), fileSize);
            documentInfoRepository.save(entity);

            return toDocumentInfo(entity);
        }
    }

    /**
     * 获取所有文档列表
     */
    public List<DocumentInfo> listDocuments() {
        return documentInfoRepository.findAll().stream()
                .map(this::toDocumentInfo)
                .collect(Collectors.toList());
    }

    /**
     * 获取单个文档信息
     */
    public DocumentInfo getDocument(String documentId) {
        return documentInfoRepository.findById(documentId)
                .map(this::toDocumentInfo)
                .orElse(null);
    }

    /**
     * 删除文档
     * 数据库元信息与向量数据分别判断，任一存在即视为删除成功，
     * 避免向量文件丢失后数据库记录永远删不掉
     */
    public boolean deleteDocument(String documentId) {
        boolean existed = documentInfoRepository.existsById(documentId);
        boolean hasVectors = vectorStore.hasDocument(documentId);

        if (!existed && !hasVectors) {
            return false;
        }

        if (hasVectors) {
            vectorStore.deleteDocument(documentId);
        }
        if (existed) {
            documentInfoRepository.deleteById(documentId);
        }
        return true;
    }

    /**
     * 初始化：加载已有文档的向量数据
     */
    public void loadExistingDocuments() {
        vectorStore.setStoragePath(config.getStoragePath());
        // 从数据库加载已有文档ID，恢复向量数据
        List<String> documentIds = documentInfoRepository.findAll().stream()
                .map(DocumentInfoEntity::getDocumentId)
                .collect(Collectors.toList());
        for (String docId : documentIds) {
            vectorStore.loadFromDisk(docId);
        }
        System.out.println("已加载 " + documentIds.size() + " 个文档的向量数据");
    }

    /**
     * 实体转模型对象
     */
    private DocumentInfo toDocumentInfo(DocumentInfoEntity entity) {
        return new DocumentInfo(
                entity.getDocumentId(),
                entity.getFileName(),
                entity.getChunkCount(),
                entity.getFileSize(),
                entity.getUploadTime()
        );
    }
}
