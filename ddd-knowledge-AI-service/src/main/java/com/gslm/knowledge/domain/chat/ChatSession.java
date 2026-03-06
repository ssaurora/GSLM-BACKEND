package com.gslm.knowledge.domain.chat;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate Root for AI Chat Session
 * Manages the conversation history and context.
 */
@Getter
@Document(collection = "ai_chat_sessions")
public class ChatSession {

    @Id
    private String id;
    private String userId;
    private String sceneId; // Contextual scene ID (Analysis/Visualization etc)
    private String modelName; // e.g., llama3:8b
    
    private List<ChatMessage> messages;
    
    private LocalDateTime createdAt;
    private LocalDateTime lastActiveAt;

    public ChatSession(String id, String userId, String sceneId, String modelName) {
        this.id = id;
        this.userId = userId;
        this.sceneId = sceneId;
        this.modelName = modelName;
        this.messages = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.lastActiveAt = LocalDateTime.now();
    }
    
    public ChatSession() {}

    public void addMessage(String role, String content) {
        this.messages.add(new ChatMessage(role, content, LocalDateTime.now()));
        this.lastActiveAt = LocalDateTime.now();
    }
}
