package com.gslm.knowledge.infrastructure.adapter;

import com.gslm.knowledge.domain.rag.RagServicePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Component
public class DifyRagAdapter implements RagServicePort {

    private final WebClient webClient;
    
    @Value("${ai.dify.api-key}")
    private String apiKey;

    public DifyRagAdapter(WebClient.Builder webClientBuilder, @Value("${ai.dify.api-url}") String apiUrl) {
        this.webClient = webClientBuilder.baseUrl(apiUrl).build();
    }

    @Override
    public Mono<String> query(String prompt, String userId) {
        return webClient.post()
                .uri("/chat-messages")
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(Map.of(
                        "inputs", Map.of(),
                        "query", prompt,
                        "response_mode", "blocking",
                        "conversation_id", "",
                        "user", userId
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    if (response.containsKey("answer")) {
                        return (String) response.get("answer");
                    }
                    return "No answer from Knowledge Base.";
                })
                .onErrorResume(e -> {
                    log.error("Error calling Dify API", e);
                    return Mono.just("Error retrieving knowledge.");
                });
    }
}
