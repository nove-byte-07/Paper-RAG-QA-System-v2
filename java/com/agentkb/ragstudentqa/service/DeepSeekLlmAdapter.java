package com.agentkb.ragstudentqa.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class DeepSeekLlmAdapter implements LlmAdapter {

    @Value("${deepseek.api.key}")
    private String apiKey;
    @Value("${deepseek.url}")
    private String url;
    @Value("${deepseek.model}")
    private String model;

    private final WebClient webClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public DeepSeekLlmAdapter() {
        this.webClient = WebClient.builder().build();
    }

    @Override
    public String chat(String prompt) {
        ObjectNode reqBody = mapper.createObjectNode();
        reqBody.put("model", model);
        reqBody.put("stream", false);
        reqBody.set("messages", mapper.createArrayNode()
                .add(mapper.createObjectNode()
                        .put("role", "user")
                        .put("content", prompt))
        );

        String resp = webClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(reqBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = mapper.readTree(resp);
            return root.at("/choices/0/message/content").asText();
        } catch (Exception e) {
            throw new RuntimeException("DeepSeek调用失败", e);
        }
    }
    /*
    @Override
    public reactor.core.publisher.Flux<String> chatStream(String prompt) {
    }
    */
}


