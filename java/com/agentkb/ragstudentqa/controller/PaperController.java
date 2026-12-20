package com.agentkb.ragstudentqa.controller;

import com.agentkb.ragstudentqa.entity.PaperChunk;
import com.agentkb.ragstudentqa.service.LlmQAService;
import com.agentkb.ragstudentqa.service.PdfUtil;
import com.agentkb.ragstudentqa.service.VectorStoreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PaperController {

    private final LlmQAService llmQAService;
    private final PdfUtil pdfUtil;
    private final VectorStoreService vectorStoreService;

    // 构造器注入
    public PaperController(LlmQAService llmQAService, PdfUtil pdfUtil, VectorStoreService vectorStoreService) {
        this.llmQAService = llmQAService;
        this.pdfUtil = pdfUtil;
        this.vectorStoreService = vectorStoreService;
    }

    // 问答接口（已加入防幻觉物理拦截）
    @GetMapping("/rag/chat")
    public String chat(String question) {
        // 1. RAG流程：先检索。注意：这里调用的 search 是咱们重构过、带余弦相似度计算的！
        String context = vectorStoreService.search(question);

        // 2. 代码层防幻觉拦截：如果检索为空，说明查无此项，直接拦截！
        if (context == null || context.trim().isEmpty()) {
            return "文档中没有该问题的相关内容，我无法回答。";
        }

        // 3. 只有命中资料，才去调用大模型（带双模型容灾兜底）
        return llmQAService.chatWithContext(question, context);
    }

    // 上传PDF接口
    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) {
        try {
            // 解析 PDF
            List<PaperChunk> chunkList = pdfUtil.readPdf(file);
            // 存入向量库
            vectorStoreService.addChunks(chunkList);
            return "上传成功，文件名：" + file.getOriginalFilename();
        } catch (Exception e) {
            // 企业级规范：不要用 e.printStackTrace()，用标准的错误输出
            System.err.println("PDF解析失败，原因: " + e.getMessage());
            return "PDF解析失败：" + e.getMessage();
        }
    }
}