package com.agentkb.ragstudentqa.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LlmFallbackFactory {

    private static final Logger log = LoggerFactory.getLogger(LlmFallbackFactory.class);

    private final DeepSeekLlmAdapter deepSeekLlmAdapter;
    private final DoubaoLlmAdapter doubaoLLmAdapter; // 注意这里是大写L

    public LlmFallbackFactory(DeepSeekLlmAdapter deepSeekLlmAdapter, DoubaoLlmAdapter doubaoLLmAdapter) {
        this.deepSeekLlmAdapter = deepSeekLlmAdapter;
        this.doubaoLLmAdapter = doubaoLLmAdapter;
    }

    public String chat(String question) {
        Exception lastException = null;

        try {
            // 尝试调用主模型（DeepSeek）
            return deepSeekLlmAdapter.chat(question);
        } catch (Exception e) {
            lastException = e;
            // 使用 log.error 替换 System.out.println，符合企业级规范
            log.error("主模型DeepSeek调用失败，自动切换豆包兜底，原因: {}", e.getMessage());
        }

        try {
            // 尝试调用备用模型（豆包）
            return doubaoLLmAdapter.chat(question);
        } catch (Exception e) {
            lastException = e;
            log.error("豆包兜底也失败，原因: {}", e.getMessage());
        }

        // 如果两个模型都挂了，抛出异常，并把最后一次的错误原因传出去
        throw new RuntimeException("所有模型均调用失败", lastException);
    }
}