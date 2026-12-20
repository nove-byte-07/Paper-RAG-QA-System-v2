package com.agentkb.ragstudentqa.service;

import com.agentkb.ragstudentqa.entity.PaperChunk;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class StructSplitService {
    private static final int CHUNK_SIZE = 450;

    // 单页文本 → 整页PaperChunk
    public PaperChunk pageToChunk(String pageText, int pageNum){
        PaperChunk chunk = new PaperChunk();
        chunk.setText(pageText);
        return chunk;
    }

    // 把一页大的PaperChunk切分成小块
    // 把一页大的PaperChunk切分成小块
    public List<PaperChunk> splitChunk(List<PaperChunk> pageList) {
        // 第一步：先统计全部文本总字符数，预估chunk总数
        int totalCharLen = 0;
        for (PaperChunk page : pageList) {
            totalCharLen += page.getText().length();
        }
        // 向上取整：总字符 / 分块大小，+1 防止整除刚好等于0的边界情况
        int expectedChunkNum = (totalCharLen + CHUNK_SIZE - 1) / CHUNK_SIZE;

        // ✅ 预分配ArrayList初始容量！
        List<PaperChunk> chunks = new ArrayList<>(expectedChunkNum);

        for (PaperChunk page : pageList) {
            String text = page.getText();
            int start = 0;
            while (start < text.length()) {
                int end = Math.min(start + CHUNK_SIZE, text.length());
                String subText = text.substring(start, end);
                PaperChunk subChunk = new PaperChunk();
                subChunk.setText(subText);
                chunks.add(subChunk);
                start = end;
            }
        }
        return chunks;
    }
}
