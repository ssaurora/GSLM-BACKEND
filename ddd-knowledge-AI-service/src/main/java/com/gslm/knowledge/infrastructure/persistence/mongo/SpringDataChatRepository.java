package com.gslm.knowledge.infrastructure.persistence.mongo;

import com.gslm.knowledge.domain.chat.ChatSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SpringDataChatRepository extends MongoRepository<ChatSession, String> {
    List<ChatSession> findByUserId(String userId);
    List<ChatSession> findBySceneId(String sceneId);
}
