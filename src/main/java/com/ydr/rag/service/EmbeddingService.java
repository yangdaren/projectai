package com.ydr.rag.service;

import com.alibaba.dashscope.embeddings.TextEmbedding;
import com.alibaba.dashscope.embeddings.TextEmbeddingParam;
import com.alibaba.dashscope.embeddings.TextEmbeddingResult;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 文本向量化服务
 * 调用阿里云百炼Embedding API，将文本转成浮点数向量
 * API Key 由 RAGConfig 统一初始化，本服务直接使用
 * @author ydr
 */
@Service
public class EmbeddingService {

    // 向量维度（text-embedding-v3是1024维，v2/v4是1536维）
    private static final int VECTOR_DIMENSION = 1024;

    /**
     * 单条文本转向量
     * @param text 输入文本
     * @return 浮点数向量（float数组）
     */
    public float[] textToVector(String text) {
        try {
            // 构建请求参数
            TextEmbeddingParam param = TextEmbeddingParam.builder()
                    .model("qwen3.7-text-embedding")  // 推荐用v3，性价比高
                    .texts(Collections.singletonList(text))
                    .build();

            // 调用API
            TextEmbedding embedding = new TextEmbedding();
            TextEmbeddingResult result = embedding.call(param);

            // 提取向量（API返回的是List<Double>，转成float[]）
            List<Double> doubleVector = result.getOutput().getEmbeddings()
                    .get(0).getEmbedding();

            float[] floatVector = new float[doubleVector.size()];
            for (int i = 0; i < doubleVector.size(); i++) {
                floatVector[i] = doubleVector.get(i).floatValue();
            }

            return floatVector;

        } catch (NoApiKeyException e) {
            System.err.println("API Key错误: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 批量文本转向量（推荐，减少API调用次数）
     * DashScope API 限制每次最多 10 个文本，自动分批处理
     * @param texts 文本列表
     * @return 向量列表
     */
    public List<float[]> batchTextToVector(List<String> texts) {
        List<float[]> vectors = new ArrayList<>();

        // DashScope API 限制每次最多 10 个文本
        int batchSize = 10;

        for (int i = 0; i < texts.size(); i += batchSize) {
            // 获取当前批次的文本
            List<String> batch = texts.subList(i, Math.min(i + batchSize, texts.size()));

            try {
                TextEmbeddingParam param = TextEmbeddingParam.builder()
                        .model("qwen3.7-text-embedding")
                        .texts(batch)
                        .build();

                TextEmbedding embedding = new TextEmbedding();
                TextEmbeddingResult result = embedding.call(param);

                // 遍历所有结果
                for (int j = 0; j < result.getOutput().getEmbeddings().size(); j++) {
                    List<Double> doubleVector = result.getOutput().getEmbeddings()
                            .get(j).getEmbedding();
                    float[] floatVector = new float[doubleVector.size()];
                    for (int k = 0; k < doubleVector.size(); k++) {
                        floatVector[k] = doubleVector.get(k).floatValue();
                    }
                    vectors.add(floatVector);
                }

                System.out.println("已处理 " + Math.min(i + batchSize, texts.size()) + "/" + texts.size() + " 个文本块");

            } catch (NoApiKeyException e) {
                System.err.println("API Key错误: " + e.getMessage());
                e.printStackTrace();
            }
        }

        return vectors;
    }


    /**
     * 获取向量维度
     */
    public int getVectorDimension() {
        return VECTOR_DIMENSION;
    }
}
