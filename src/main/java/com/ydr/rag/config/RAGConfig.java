package com.ydr.rag.config;

import com.alibaba.dashscope.utils.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import javax.annotation.PostConstruct;

/**
 * RAG系统配置类，用于配置RAG系统 various parameters.
 * @author ydr
 */
@Configuration
public class RAGConfig {

    /**
     * API密钥，用于访问DashScope服务
     */
    @Value("${rag.api-key}")
    private String apiKey;

    /**
     * 文档分块大小，默认500个字符
     */
    @Value("${rag.chunk-size:500}")
    private int chunkSize;

    /**
     * 检索时返回的最相似文档数量，默认3个
     */
    @Value("${rag.top-k:3}")
    private int topK;

    /**
     * LLM温度参数，控制生成文本的随机性，默认0.1
     */
    @Value("${rag.temperature:0.1}")
    private double temperature;

    /**
     * 嵌入模型名称，取值需与百炼平台上的模型名一致
     */
    @Value("${rag.embedding-model:qwen3.7-text-embedding}")
    private String embeddingModel;

    /**
     * 大语言模型名称，取值需与百炼平台上的模型名一致，多模态模型走 MultiModalConversation 接口
     */
    @Value("${rag.llm-model:qwen3.8-max}")
    private String llmModel;

    /**
     * 向量存储路径，默认./rag_data
     */
    @Value("${rag.storage-path:./rag_data}")
    private String storagePath;

    @PostConstruct
    public void init() {
        if (apiKey != null && !apiKey.isEmpty()) {
            Constants.apiKey = apiKey;
            System.out.println("RAG系统初始化完成");
        } else {
            System.err.println("警告：未设置DASHSCOPE_API_KEY环境变量");
        }
    }

    // Getters
    public int getChunkSize() { return chunkSize; }
    public int getTopK() { return topK; }
    public double getTemperature() { return temperature; }
    public String getEmbeddingModel() { return embeddingModel; }
    public String getLlmModel() { return llmModel; }
    public String getStoragePath() { return storagePath; }
}
