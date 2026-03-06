package com.gslm.knowledge.domain.chat;

import reactor.core.publisher.Flux;

public interface LLMClientPort {
    /**
     * Streams a chat completion from a local LLM (e.g., Ollama via Docker).
     * @param model Model name (e.g., llama3:8b)
     * @param prompt User prompt (including history context if needed)
     * @return Stream of response chunks
     */
    Flux<String> streamChat(String model, String prompt);
    
    /**
     * Synchronous chat completion.
     */
    String chat(String model, String prompt);
}
