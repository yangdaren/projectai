package com.ydr.rag.model;

import lombok.Data;

import java.util.Date;

/**
 * DocumentInfo class represents the information of a document.
 * It contains the document ID, file name, chunk count, upload time, and file size.
 * 文档信息类
 * @author ydr
 */
@Data
public class DocumentInfo {
    /**
     * 文档唯一标识ID
     */
    private String documentId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文档分块数量
     */
    private long chunkCount;

    /**
     * 文档上传时间
     */
    private Date uploadTime;

    /**
     * 文件大小（字节）
     */
    private long fileSize;

    // Constructors
    public DocumentInfo(String documentId, String fileName, long chunkCount, long fileSize) {
        this.documentId = documentId;
        this.fileName = fileName;
        this.chunkCount = chunkCount;
        this.fileSize = fileSize;
        this.uploadTime = new Date();
    }

    // Getters and Setters
//    public String getDocumentId() { return documentId; }
//    public void setDocumentId(String documentId) { this.documentId = documentId; }
//    public String getFileName() { return fileName; }
//    public void setFileName(String fileName) { this.fileName = fileName; }
//    public long getChunkCount() { return chunkCount; }
//    public void setChunkCount(long chunkCount) { this.chunkCount = chunkCount; }
//    public Date getUploadTime() { return uploadTime; }
//    public void setUploadTime(Date uploadTime) { this.uploadTime = uploadTime; }
//    public long getFileSize() { return fileSize; }
//    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
}
