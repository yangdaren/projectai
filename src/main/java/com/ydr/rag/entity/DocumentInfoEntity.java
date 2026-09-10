package com.ydr.rag.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * 文档信息实体类 - 持久化文档元信息
 * @author ydr
 */
@Entity
@Table(name = "document_info")
public class DocumentInfoEntity {

    @Id
    @Column(length = 64)
    private String documentId;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private long chunkCount;

    @Column(nullable = false)
    private Date uploadTime;

    @Column(nullable = false)
    private long fileSize;

    // 默认构造函数
    public DocumentInfoEntity() {}

    public DocumentInfoEntity(String documentId, String fileName, long chunkCount, long fileSize) {
        this.documentId = documentId;
        this.fileName = fileName;
        this.chunkCount = chunkCount;
        this.fileSize = fileSize;
        this.uploadTime = new Date();
    }

    // Getters and Setters
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public long getChunkCount() { return chunkCount; }
    public void setChunkCount(long chunkCount) { this.chunkCount = chunkCount; }

    public Date getUploadTime() { return uploadTime; }
    public void setUploadTime(Date uploadTime) { this.uploadTime = uploadTime; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
}
