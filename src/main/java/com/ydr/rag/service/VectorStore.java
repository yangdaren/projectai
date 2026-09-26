package com.ydr.rag.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ydr.rag.config.RAGConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.io.*;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 支持持久化的向量存储
 * 支持多文档隔离
 * 支持向量的添加、检索和删除
 * @author ydr
 */
@Component
public class VectorStore {

    @Autowired
    private RAGConfig ragConfig;

    // 文档ID -> 文档中的所有向量条目
    private final Map<String, List<VectorEntry>> documentStore = new ConcurrentHashMap<>();

    // 存储路径
    private String storagePath;
    private final Gson gson = new Gson();

    /**
     * 启动时提前创建存储目录，确保 H2 数据库文件路径存在
     */
    @PostConstruct
    public void init() {
        this.storagePath = ragConfig.getStoragePath();
        new File(storagePath).mkdirs();
    }

    private static class VectorEntry implements Serializable {
        String id;
        String text;
        float[] vector;
        String documentId;

        VectorEntry(String id, String text, float[] vector, String documentId) {
            this.id = id;
            this.text = text;
            this.vector = vector;
            this.documentId = documentId;
        }
    }

    public void setStoragePath(String path) {
        this.storagePath = path;
        new File(path).mkdirs();
    }

    private File fileFor(String documentId) {
        return new File(storagePath, documentId + ".json");
    }

    /**
     * 添加文档的所有向量
     * 支持向量的添加
     */
    public void addDocument(String documentId, List<String> texts, List<float[]> vectors) {
        if (texts.size() != vectors.size()) {
            throw new IllegalArgumentException("texts和vectors数量不匹配");
        }

        List<VectorEntry> entries = new CopyOnWriteArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            entries.add(new VectorEntry(
                    documentId + "_" + i,
                    texts.get(i),
                    vectors.get(i),
                    documentId
            ));
        }

        documentStore.put(documentId, entries);
        saveToDisk(documentId);  // 持久化
    }

    /**
     * 在指定文档或所有文档中检索
     * 指定了 documentId 但该文档不存在时返回空结果，不会退化成全库检索
     */
    public List<SearchResult> search(float[] queryVector, int topK, String documentId) {
        List<VectorEntry> allEntries = new ArrayList<>();

        if (documentId != null && !documentId.trim().isEmpty()) {
            List<VectorEntry> entries = documentStore.get(documentId);
            if (entries == null) {
                return Collections.emptyList();
            }
            allEntries.addAll(entries);
        } else {
            // 未指定文档时搜索所有文档
            for (List<VectorEntry> entries : documentStore.values()) {
                allEntries.addAll(entries);
            }
        }

        if (allEntries.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算相似度
        List<SearchResult> results = new ArrayList<>();
        for (VectorEntry entry : allEntries) {
            double similarity = cosineSimilarity(queryVector, entry.vector);
            results.add(new SearchResult(entry.text, similarity, entry.documentId));
        }

        // 排序取TopK
        results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return new ArrayList<>(results.subList(0, Math.min(topK, results.size())));
    }

    private double cosineSimilarity(float[] a, float[] b) {
        double dotProduct = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 持久化到磁盘
     * 支持向量的持久化
     */
    private void saveToDisk(String documentId) {
        if (storagePath == null) return;

        try (Writer writer = new FileWriter(fileFor(documentId))) {
            List<VectorEntry> entries = documentStore.get(documentId);
            gson.toJson(entries, writer);
        } catch (IOException e) {
            System.err.println("保存文档失败: " + e.getMessage());
        }
    }

    /**
     * 从磁盘加载
     * 支持向量的加载
     */
    public void loadFromDisk(String documentId) {
        if (storagePath == null) return;

        File file = fileFor(documentId);
        if (!file.exists()) return;

        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<List<VectorEntry>>(){}.getType();
            List<VectorEntry> entries = gson.fromJson(reader, type);
            if (entries == null || entries.isEmpty()) {
                return;
            }
            documentStore.put(documentId, new CopyOnWriteArrayList<>(entries));
        } catch (IOException e) {
            System.err.println("加载文档失败: " + e.getMessage());
        }
    }

    public List<String> getDocumentIds() {
        return new ArrayList<>(documentStore.keySet());
    }

    public int getChunkCount(String documentId) {
        List<VectorEntry> entries = documentStore.get(documentId);
        return entries == null ? 0 : entries.size();
    }

    public boolean hasDocument(String documentId) {
        return documentStore.containsKey(documentId);
    }

    public void deleteDocument(String documentId) {
        documentStore.remove(documentId);
        if (storagePath == null) return;

        File file = fileFor(documentId);
        if (file.exists() && !file.delete()) {
            System.err.println("删除向量文件失败: " + file.getAbsolutePath());
        }
    }

    public static class SearchResult {
        private final String text;
        private final double score;
        private final String documentId;

        public SearchResult(String text, double score, String documentId) {
            this.text = text;
            this.score = score;
            this.documentId = documentId;
        }

        public String getText() { return text; }
        public double getScore() { return score; }
        public String getDocumentId() { return documentId; }
    }
}
