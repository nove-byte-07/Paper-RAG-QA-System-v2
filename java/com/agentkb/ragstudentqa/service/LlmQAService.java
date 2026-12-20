package com.agentkb.ragstudentqa.service;

import org.springframework.stereotype.Service;

@Service
public class LlmQAService {

    private final LlmFallbackFactory llmFallbackFactory;

    public LlmQAService(LlmFallbackFactory llmFallbackFactory) {
        this.llmFallbackFactory = llmFallbackFactory;
    }

    public String chatWithContext(String question, String context) {
        String template = """
                【参考资料】
                {context}
                
                【回答规则，严格遵守】
                1. 你只能使用【参考资料】里面的信息回答用户问题。
                2. 如果参考资料为空、或者资料里找不到对应答案，直接固定回复：文档中没有该问题的相关内容。
                3. 严禁调用你自己的知识库、严禁编造事实、严禁拓展资料以外的内容。
                4. 不要额外解释、不要道歉，严格按规则输出。
                
                用户问题：%s
                """.formatted(question);
        String finalPrompt = template.replace("{context}", context);
        return llmFallbackFactory.chat(finalPrompt);
    }

    public String chat(String question) {
        return chatWithContext(question, "");
    }
}
