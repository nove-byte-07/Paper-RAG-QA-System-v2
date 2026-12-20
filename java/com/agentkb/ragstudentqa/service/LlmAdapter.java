package com.agentkb.ragstudentqa.service;

public interface LlmAdapter {
    // 同步方法，当前使用
    String chat(String prompt);

    // 流式方法注释保留，后续想用直接打开
    // reactor.core.publisher.Flux<String> chatStream(String prompt);
}
