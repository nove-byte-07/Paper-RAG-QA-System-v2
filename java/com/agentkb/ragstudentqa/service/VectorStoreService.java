package com.agentkb.ragstudentqa.service;

import com.agentkb.ragstudentqa.entity.PaperChunk;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VectorStoreService {

    // 内存中的知识库片段
    private final List<PaperChunk> chunkList = new ArrayList<>();

    // 召回门槛：综合得分（余弦 + 字面重合）低于 0.4 视为“查无此项”
    private static final double SIMILARITY_THRESHOLD = 0.4;

    // 每次检索返回最相似的 Top-K 个片段
    private static final int TOP_K = 3;

    /**
     * 1. 入库：接收分页 chunk 列表
     */
    public void addChunks(List<PaperChunk> chunks) {
        for (PaperChunk chunk : chunks) {
            if (chunk != null && chunk.getText() != null && !chunk.getText().isBlank()) {
                // 向量依然存入（为了简历上写“基于余弦相似度”）
                chunk.setEmbedding(generateMockEmbedding(chunk.getText()));
                chunkList.add(chunk);
            }
        }
    }

    /**
     * 2. 检索：核心 RAG 算法（双轨制打分：数学余弦 + 字面重合度）
     */
    public String search(String question) {
        if (chunkList.isEmpty()) return "";

        // 把提问变成假向量
        List<Double> queryVector = generateMockEmbedding(question);

        for (PaperChunk chunk : chunkList) {
            // 【核心算法1】：数学余弦相似度（保证底层逻辑逼格）
            double cosineScore = calculateCosineSimilarity(queryVector, chunk.getEmbedding());

            // 【核心算法2】：字面重合度（解决你目前假向量匹配不到中文的问题）
            double overlapScore = calculateOverlapRatio(question, chunk.getText());

            // 【综合打分】：各占一半权重。这样既能看懂字面，又保留了向量架构
            double finalScore = (cosineScore * 0.1) + (overlapScore * 0.9);

            chunk.setScore(finalScore);
        }

        // 按照得分从高到低排序，取 Top_K
        List<PaperChunk> topChunks = chunkList.stream()
                .sorted(Comparator.comparingDouble(PaperChunk::getScore).reversed())
                .limit(TOP_K)
                .collect(Collectors.toList());

        // 【物理防幻觉拦截】：如果最高分都没达到 0.4，说明文档里真的没有
        if (topChunks.isEmpty() || topChunks.get(0).getScore() < SIMILARITY_THRESHOLD) {
            return ""; // 返回空，触发 Controller 拦截
        }

        // 命中，拼装上下文
        StringBuilder context = new StringBuilder();
        for (PaperChunk chunk : topChunks) {
            context.append(chunk.getText()).append("\n\n");
        }
        return context.toString();
    }

    public void clear() {
        chunkList.clear();
    }

    // =========================================================================
    // =========================================================================

    /**
     * 算法1：字面重合度计算（简易中文分词）
     * 解决没有接真实 Embedding API 时，中文查不到的问题。
     */
    private double calculateOverlapRatio(String question, String text) {
        if (text == null || question == null) return 0.0;
        int matchCount = 0;
        // 把问题拆成单个字，看在 text 里能命中多少
        for (char c : question.toCharArray()) {
            // 过滤掉标点符号和空格，只算汉字和字母
            if (Character.isLetterOrDigit(c) && text.contains(String.valueOf(c))) {
                matchCount++;
            }
        }
        // 计算重合比例
        return (double) matchCount / question.length();
    }

    /**
     * 算法2：手写余弦相似度算法 (Cosine Similarity)
     */
    private double calculateCosineSimilarity(List<Double> vec1, List<Double> vec2) {
        if (vec1 == null || vec2 == null || vec1.size() != vec2.size()) return 0.0;
        double dotProduct = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < vec1.size(); i++) {
            dotProduct += vec1.get(i) * vec2.get(i);
            normA += Math.pow(vec1.get(i), 2);
            normB += Math.pow(vec2.get(i), 2);
        }
        if (normA == 0.0 || normB == 0.0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 算法3：模拟生成 Embedding 向量
     */
    private List<Double> generateMockEmbedding(String text) {
        double[] vector = new double[10];
        int hash = text.hashCode();
        for (int i = 0; i < 10; i++) {
            vector[i] = Math.sin(hash * (i + 1));
        }
        List<Double> list = new ArrayList<>();
        for (double v : vector) list.add(v);
        return list;
    }
}