package com.ydr.rag.model;


import lombok.Data;

/**
 * AskRequest class represents a request for asking a question.
 * It contains the question, an optional document ID, and an optional top K value.
 * 请求参数类
 * @author ydr
 */
@Data
public class AskRequest {
    /**
     * 用户提问的问题内容
     */
    private String question;

    /**
     * 可选：指定在哪个文档中搜索，为空时搜索所有文档
     */
    private String documentId;

    /**
     * 可选：覆盖默认的topK值，指定返回的最相似文档数量
     */
    private Integer topK;

    // Getters and Setters
//    public String getQuestion() { return question; }
//    public void setQuestion(String question) { this.question = question; }
//    public String getDocumentId() { return documentId; }
//    public void setDocumentId(String documentId) { this.documentId = documentId; }
//    public Integer getTopK() { return topK; }
//    public void setTopK(Integer topK) { this.topK = topK; }
}