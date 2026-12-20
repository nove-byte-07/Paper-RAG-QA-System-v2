package com.agentkb.ragstudentqa.entity;

import java.util.List;

public class PaperChunk {
    private String text;
    private List<Double> embedding; // 存放文本的向量
    private double score;            // 存放检索时的相似度得分

    // Getters 和 Setters (如果你用了 @Data 就不用手写)
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<Double> getEmbedding() { return embedding; }
    public void setEmbedding(List<Double> embedding) { this.embedding = embedding; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}