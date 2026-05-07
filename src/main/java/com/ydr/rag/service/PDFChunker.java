package com.ydr.rag.service;

import org.apache.commons.io.IOUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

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

    // 每块的最大字符数（可以根据需要调整）
    private static final int CHUNK_SIZE = 500;

//    public static void main(String[] args) {
//        String pdfPath = "E:\\jingyanwen.pdf"; // 替换成你的PDF路径
//
//        try {
//            // 1. 读取PDF所有文字
//            String fullText = extractTextFromPDF(pdfPath);
//            System.out.println("总字符数: " + fullText.length());
//
//            // 2. 切分成块
//            List<String> chunks = splitIntoChunks(fullText);
//
//            // 3. 打印结果预览
//            System.out.println("共切成 " + chunks.size() + " 块");
//            for (int i = 0; i < Math.min(3, chunks.size()); i++) {
//                System.out.println("\n--- 第 " + (i+1) + " 块 ---");
//                System.out.println(chunks.get(i).substring(0, Math.min(100, chunks.get(i).length())) + "...");
//            }
//
//        } catch (IOException e) {
//            System.err.println("读取PDF出错: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }

    /**
     * 从PDF文件中提取全部文字
     */
    public static String extractTextFromPDF(String pdfPath) throws IOException {
        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            // 清理：合并多个换行和空格
            return text.replaceAll("\\s+", " ").trim();
        }
    }

    /**
     * 从PDF输入流中提取全部文字
     */
    public static String extractTextFromPDF(InputStream is) throws IOException {
        try (PDDocument document = Loader.loadPDF(IOUtils.toByteArray(is) )) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            // 清理：合并多个换行和空格
            return text.replaceAll("\\s+", " ").trim();
        }
    }

    /**
     * 将长文本按字符数切分，尽量在句子边界处切
     */
    public static List<String> splitIntoChunks(String text) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());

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
     * 将长文本按字符数切分，尽量在句子边界处切
     */
    public static List<String> splitIntoChunks(String text,int chunk_size) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunk_size, text.length());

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
    private static int findLastSentenceBoundary(String text, int start, int end) {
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
}
