package com.ydr.rag.service;

import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.ydr.rag.config.RAGConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * RAG服务类
 * @author ydr
 */
@Service
public class RAGService {

    @Autowired
    private RAGConfig config;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private EmbeddingService embeddingService;

    /**
     * 问答接口 - 一次调用同时返回答案和检索结果
     * 出错时返回 AskResult.error(...)，由调用方决定如何响应，避免把错误信息当成正常答案返回
     */
    public AskResult ask(String question, String documentId, Integer topK) {
        if (question == null || question.trim().isEmpty()) {
            return AskResult.error("问题不能为空");
        }

        int k = topK != null ? topK : config.getTopK();

        // 1. 问题转向量
        float[] queryVector;
        try {
            queryVector = embeddingService.textToVector(question);
        } catch (Exception e) {
            return AskResult.error("问题向量化失败: " + e.getMessage());
        }

        // 2. 检索相关段落（只做一次）
        List<VectorStore.SearchResult> results = vectorStore.search(queryVector, k, documentId);
        if (results.isEmpty()) {
            return new AskResult("未找到相关内容，请确认文档已正确上传", results);
        }

        // 3. 构建提示词
        String prompt = buildPrompt(question, results);

        // 4. 调用大模型
        try {
            return new AskResult(callLLM(prompt), results);
        } catch (Exception e) {
            return AskResult.error("AI服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 问答结果（包含答案与检索段落，或错误信息）
     */
    public static class AskResult {
        private final String answer;
        private final List<VectorStore.SearchResult> results;
        private final String error;

        public AskResult(String answer, List<VectorStore.SearchResult> results) {
            this(answer, results, null);
        }

        private AskResult(String answer, List<VectorStore.SearchResult> results, String error) {
            this.answer = answer;
            this.results = results;
            this.error = error;
        }

        /**
         * 构造失败结果
         */
        public static AskResult error(String message) {
            return new AskResult(null, Collections.emptyList(), message);
        }

        public String getAnswer() { return answer; }
        public List<VectorStore.SearchResult> getResults() { return results; }
        public String getError() { return error; }
        public boolean isError() { return error != null; }
    }

    private String buildPrompt(String question, List<VectorStore.SearchResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下参考资料回答用户的问题。\n");
        sb.append("注意事项：\n");
        sb.append("1. 只基于参考资料的内容回答\n");
        sb.append("2. 如果参考资料中没有相关信息，请直接说\"根据现有文档无法回答这个问题\"\n");
        sb.append("3. 回答要简洁、准确\n\n");
        sb.append("参考资料：\n");

        for (int i = 0; i < results.size(); i++) {
            sb.append("【段落").append(i + 1).append("】\n");
            sb.append(results.get(i).getText()).append("\n\n");
        }

        sb.append("用户问题：").append(question).append("\n\n");
        sb.append("请回答：");
        return sb.toString();
    }

    private String callLLM(String prompt) throws Exception {
        // 构建系统消息
        Map<String, Object> systemContent = new HashMap<>();
        systemContent.put("text", "你是一个专业的文档问答助手，严格基于提供的参考资料回答用户问题。");
        MultiModalMessage systemMsg = MultiModalMessage.builder()
                .role(Role.SYSTEM.getValue())
                .content(Collections.singletonList(systemContent))
                .build();

        // 构建用户消息
        Map<String, Object> userContent = new HashMap<>();
        userContent.put("text", prompt);
        MultiModalMessage userMsg = MultiModalMessage.builder()
                .role(Role.USER.getValue())
                .content(Collections.singletonList(userContent))
                .build();

        // 构建请求参数
        MultiModalConversationParam param = MultiModalConversationParam.builder()
                .model(config.getLlmModel())
                .messages(Arrays.asList(systemMsg, userMsg))
                .parameters(Collections.singletonMap("temperature", config.getTemperature()))
                .build();

        // 调用多模态接口（qwen3.8-max 等多模态模型必须用此接口）
        MultiModalConversation conversation = new MultiModalConversation();
        MultiModalConversationResult result = conversation.call(param);

        return result.getOutput().getChoices().get(0).getMessage().getContent().get(0).get("text").toString();

        /* 纯文本模型（如 qwen-turbo、qwen-plus）使用 Generation 接口：
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("你是一个专业的文档问答助手，严格基于提供的参考资料回答用户问题。")
                .build();
        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(prompt)
                .build();
        GenerationParam param = GenerationParam.builder()
                .model(config.getLlmModel())
                .messages(Arrays.asList(systemMsg, userMsg))
                .parameters(Collections.singletonMap("temperature", config.getTemperature()))
                .maxTokens(1500)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
        Generation generation = new Generation();
        GenerationResult result = generation.call(param);
        return result.getOutput().getChoices().get(0).getMessage().getContent();
        */
    }
}
