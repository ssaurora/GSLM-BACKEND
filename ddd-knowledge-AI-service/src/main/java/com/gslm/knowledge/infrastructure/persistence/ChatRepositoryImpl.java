package com.gslm.knowledge.infrastructure.persistence;

import com.gslm.knowledge.domain.chat.ChatRepository;
import com.gslm.knowledge.domain.chat.ChatSession;
import com.gslm.knowledge.infrastructure.persistence.mongo.SpringDataChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChatRepositoryImpl implements ChatRepository {

    private final SpringDataChatRepository springDataRepository;

    @Override
    public ChatSession save(ChatSession session) {
        return springDataRepository.save(session);
    }

    @Override
    public Optional<ChatSession> findById(String id) {
        return springDataRepository.findById(id);
    }

    @Override
    public List<ChatSession> findByUserId(String userId) {
        return springDataRepository.findByUserId(userId);
    }

    @Override
    public List<ChatSession> findBySceneId(String sceneId) {
        return springDataRepository.findBySceneId(sceneId);
    }
}
