package com.gslm.knowledge.domain.chat;

import java.util.Optional;
import java.util.List;

public interface ChatRepository {
    ChatSession save(ChatSession session);
    Optional<ChatSession> findById(String id);
    List<ChatSession> findByUserId(String userId);
    List<ChatSession> findBySceneId(String sceneId);
}
