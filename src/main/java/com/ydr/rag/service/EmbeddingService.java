package com.ydr.rag.service;

import com.alibaba.dashscope.embeddings.TextEmbedding;
import com.alibaba.dashscope.embeddings.TextEmbeddingParam;
import com.alibaba.dashscope.embeddings.TextEmbeddingResult;
import com.ydr.rag.config.RAGConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 文本向量化服务
 * 调用阿里云百炼Embedding API，将文本转成浮点数向量
 * API Key 与模型名由 RAGConfig 统一提供
 * @author ydr
 */
@Service
public class EmbeddingService {

    /** DashScope 单次请求最多支持 10 条文本 */
    private static final int BATCH_SIZE = 10;

    @Autowired
    private RAGConfig config;

    /**
     * 单条文本转向量
     * @param text 输入文本
     * @return 浮点数向量（float数组）
     */
    public float[] textToVector(String text) {
        List<float[]> vectors = batchTextToVector(Collections.singletonList(text));
        return vectors.get(0);
    }

    /**
     * 批量文本转向量（推荐，减少API调用次数）
     * 自动按 10 条一批调用，任一批次失败即整体抛出，避免返回数量不一致的向量
     * @param texts 文本列表
     * @return 与输入文本顺序一致的向量列表
     */
    public List<float[]> batchTextToVector(List<String> texts) {
        List<float[]> vectors = new ArrayList<>();
        if (texts == null || texts.isEmpty()) {
            return vectors;
        }

        for (int i = 0; i < texts.size(); i += BATCH_SIZE) {
            List<String> batch = texts.subList(i, Math.min(i + BATCH_SIZE, texts.size()));

            TextEmbeddingParam param = TextEmbeddingParam.builder()
                    .model(config.getEmbeddingModel())
                    .texts(batch)
                    .build();

            TextEmbeddingResult result;
            try {
                result = new TextEmbedding().call(param);
            } catch (Exception e) {
                // 包含未配置 API Key、网络异常、模型名错误等情况，统一带上批次信息抛出
                throw new IllegalStateException("文本向量化失败（第 " + (i + 1) + "-"
                        + Math.min(i + BATCH_SIZE, texts.size()) + " 条）: " + e.getMessage(), e);
            }

            for (int j = 0; j < result.getOutput().getEmbeddings().size(); j++) {
                List<Double> doubleVector = result.getOutput().getEmbeddings().get(j).getEmbedding();
                float[] floatVector = new float[doubleVector.size()];
                for (int k = 0; k < doubleVector.size(); k++) {
                    floatVector[k] = doubleVector.get(k).floatValue();
                }
                vectors.add(floatVector);
            }
        }

        if (vectors.size() != texts.size()) {
            throw new IllegalStateException("向量化结果数量与文本数量不一致: "
                    + vectors.size() + " != " + texts.size());
        }

        return vectors;
    }
}
