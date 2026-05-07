package com.ydr.rag.model;

import lombok.Data;
import java.util.List;

/**
 * AskResponse class represents the response to a question.
 * It contains the question, answer, retrieved chunks, elapsed time, and success status.
 * 响应参数类
 * @author ydr
 */
@Data
public class AskResponse {
    /**
     * 用户提问的问题内容
     */
    private String question;

    /**
     * LLM生成的回答内容
     */
    private String answer;

    /**
     * 检索到的相关文档块列表，用于调试
     */
    private List<RetrievedChunk> retrievedChunks;

    /**
     * 请求处理耗时（毫秒）
     */
    private long elapsedMs;

    /**
     * 请求是否成功
     */
    private boolean success;

    /**
     * 错误信息，当success为false时包含错误详情
     */
    private String errorMessage;

    /**
     * 内部类：检索到的段落信息
     */
    @Data
    public static class RetrievedChunk {
        /**
         * 检索到的文本内容
         */
        private String text;

        /**
         * 与查询的相似度分数
         */
        private double similarity;

        /**
         * 所属文档的ID
         */
        private String documentId;

        public RetrievedChunk(String text, double similarity, String documentId) {
            this.text = text;
            this.similarity = similarity;
            this.documentId = documentId;
        }

        // Getters
//        public String getText() { return text; }
//        public double getSimilarity() { return similarity; }
//        public String getDocumentId() { return documentId; }
    }

    // Constructors
    public static AskResponse success(String question, String answer,
                                      List<RetrievedChunk> chunks, long elapsedMs) {
        AskResponse resp = new AskResponse();
        resp.question = question;
        resp.answer = answer;
        resp.retrievedChunks = chunks;
        resp.elapsedMs = elapsedMs;
        resp.success = true;
        return resp;
    }

    public static AskResponse error(String question, String errorMessage) {
        AskResponse resp = new AskResponse();
        resp.question = question;
        resp.errorMessage = errorMessage;
        resp.success = false;
        return resp;
    }

    // Getters
//    public String getQuestion() { return question; }
//    public String getAnswer() { return answer; }
//    public List<RetrievedChunk> getRetrievedChunks() { return retrievedChunks; }
//    public long getElapsedMs() { return elapsedMs; }
//    public boolean isSuccess() { return success; }
//    public String getErrorMessage() { return errorMessage; }
}
