package com.ydr.rag.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF分块处理工具类
 * 提供从PDF文件中提取文字并切分成固定大小块的功能
 * @version 1.0
 * @author ydr
 */
@Component
public class PDFChunker {

    // 默认每块的最大字符数
    private static final int DEFAULT_CHUNK_SIZE = 500;

    /**
     * 从PDF文件中提取全部文字
     */
    public String extractTextFromPDF(String pdfPath) throws IOException {
        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            return extractText(document);
        }
    }

    /**
     * 从PDF输入流中提取全部文字
     */
    public String extractTextFromPDF(InputStream is) throws IOException {
        try (PDDocument document = Loader.loadPDF(readAllBytes(is))) {
            return extractText(document);
        }
    }

    private String extractText(PDDocument document) throws IOException {
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        // 清理：合并多个换行和空格
        return text.replaceAll("\\s+", " ").trim();
    }

    /**
     * 将长文本按默认字符数切分，尽量在句子边界处切
     */
    public List<String> splitIntoChunks(String text) {
        return splitIntoChunks(text, DEFAULT_CHUNK_SIZE);
    }

    /**
     * 将长文本按指定字符数切分，尽量在句子边界处切
     */
    public List<String> splitIntoChunks(String text, int chunkSize) {
        if (chunkSize <= 0) {
            throw new IllegalArgumentException("chunkSize必须大于0，当前值: " + chunkSize);
        }

        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());

            // 如果不是最后一块，尝试在句号、问号、感叹号或换行处切分
            if (end < text.length()) {
                int lastPeriod = findLastSentenceBoundary(text, start, end);
                if (lastPeriod > start) {
                    end = lastPeriod + 1; // 包含句号
                }
            }

            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            start = end;
        }

        return chunks;
    }

    /**
     * 在指定范围内找最后一个句子结束符（。！？.!?）
     */
    private int findLastSentenceBoundary(String text, int start, int end) {
        int lastBoundary = -1;
        String boundaries = "。！？.!?";

        for (int i = start; i < end && i < text.length(); i++) {
            if (boundaries.indexOf(text.charAt(i)) >= 0) {
                lastBoundary = i;
            }
        }

        // 如果没找到句号，就找空格或逗号作为次优选择
        if (lastBoundary == -1) {
            for (int i = end - 1; i >= start; i--) {
                char c = text.charAt(i);
                if (c == ' ' || c == '，' || c == ',') {
                    lastBoundary = i;
                    break;
                }
            }
        }

        return lastBoundary == -1 ? end - 1 : lastBoundary;
    }

    /**
     * 读取输入流的全部字节（Java 8 环境，避免引入 commons-io 依赖）
     */
    private byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = is.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toByteArray();
    }
}
