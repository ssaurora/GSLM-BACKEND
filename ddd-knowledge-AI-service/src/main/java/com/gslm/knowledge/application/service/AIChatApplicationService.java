package com.gslm.knowledge.application.service;

import cn.hutool.core.util.IdUtil;
import com.gslm.knowledge.application.command.StartChatCommand;
import com.gslm.knowledge.domain.chat.ChatRepository;
import com.gslm.knowledge.domain.chat.ChatSession;
import com.gslm.knowledge.domain.chat.LLMClientPort;
import com.gslm.knowledge.domain.rag.RagServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIChatApplicationService {

    private final ChatRepository chatRepository;
    private final LLMClientPort llmClient;
    private final RagServicePort ragService;

    @Transactional
    public Flux<String> chat(StartChatCommand command) {
        // 1. Create or retrieve session
        // For simplicity, we create a new session if not provided, or we could look up by context.
        // Here we just log the intent.
        String sessionId = IdUtil.randomUUID();
        ChatSession session = new ChatSession(sessionId, command.getUserId(), command.getSceneId(), command.getModelName());
        session.addMessage("user", command.getPrompt());
        chatRepository.save(session);

        // 2. Prepare Prompt
        // If RAG is enabled, we first fetch context from RAG service
        Flux<String> responseStream;
        if (command.isUseRag()) {
             responseStream = ragService.query(command.getPrompt(), command.getUserId())
                    .flatMapMany(context -> {
                        String augmentedPrompt = "Context: " + context + "\n\nQuestion: " + command.getPrompt();
                        return llmClient.streamChat(command.getModelName(), augmentedPrompt);
                    });
        } else {
            responseStream = llmClient.streamChat(command.getModelName(), command.getPrompt());
        }
        
        // 3. Save Assistant Response (This is tricky with Flux, usually we'd aggregate and save after completion)
        // For this demo, we won't implement the reactive save-back logic to MongoDB to keep it simple,
        // but in production, you'd use doOnComplete to append the full response to the session.
        
        return responseStream.doOnComplete(() -> {
            // Logic to update session with full assistant response
            log.info("Chat completed for session {}", sessionId);
        });
    }
}
