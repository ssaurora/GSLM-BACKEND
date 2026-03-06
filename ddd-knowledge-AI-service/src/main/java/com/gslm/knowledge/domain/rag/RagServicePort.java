package com.gslm.knowledge.domain.rag;

import reactor.core.publisher.Mono;

public interface RagServicePort {
    /**
     * Queries the RAG system (e.g., Dify) with a prompt.
     * @param prompt User's question
     * @param userId User identifier
     * @return The AI's response
     */
    Mono<String> query(String prompt, String userId);
}
