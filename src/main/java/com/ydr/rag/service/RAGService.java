package com.ydr.rag.service;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.ydr.rag.config.RAGConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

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
     * 问答接口
     */
    public String ask(String question, String documentId, Integer topK) {
        int k = topK != null ? topK : config.getTopK();

        // 1. 问题转向量
        float[] queryVector = embeddingService.textToVector(question);
        if (queryVector == null) {
            return "向量化失败，请稍后重试";
        }

        // 2. 检索相关段落
        List<VectorStore.SearchResult> results = vectorStore.search(queryVector, k, documentId);
        if (results.isEmpty()) {
            return "未找到相关内容，请确认文档已正确上传";
        }

        // 3. 构建提示词
        String prompt = buildPrompt(question, results);

        // 4. 调用大模型
        return callLLM(prompt);
    }

    /**
     * 获取检索结果（不调用LLM，用于调试）
     */
    public List<VectorStore.SearchResult> retrieve(String question, String documentId, Integer topK) {
        int k = topK != null ? topK : config.getTopK();
        float[] queryVector = embeddingService.textToVector(question);
        if (queryVector == null) {
            return java.util.Collections.emptyList();
        }
        return vectorStore.search(queryVector, k, documentId);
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

    private String callLLM(String prompt) {
        try {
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
//                    .temperature(config.getTemperature())
                    .parameters(java.util.Collections.singletonMap("temperature", config.getTemperature()))// 低温度让回答更保守、准确
                    .maxTokens(1500)//设置生成长度限制
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE) // 添加结果格式
                    .build();

            Generation generation = new Generation();
            GenerationResult result = generation.call(param);

            return result.getOutput().getChoices().get(0).getMessage().getContent();

        } catch (Exception e) {
            return "AI服务调用失败: " + e.getMessage();
        }
    }
}
