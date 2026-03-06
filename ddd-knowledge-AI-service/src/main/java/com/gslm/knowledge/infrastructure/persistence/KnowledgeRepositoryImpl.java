package com.gslm.knowledge.infrastructure.persistence;

import com.gslm.knowledge.domain.knowledge.KnowledgeRepository;
import com.gslm.knowledge.domain.knowledge.UserKnowledgeInfo;
import com.gslm.knowledge.infrastructure.persistence.mongo.SpringDataKnowledgeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class KnowledgeRepositoryImpl implements KnowledgeRepository {

    private final SpringDataKnowledgeRepository springDataRepository;

    @Override
    public UserKnowledgeInfo save(UserKnowledgeInfo info) {
        return springDataRepository.save(info);
    }

    @Override
    public Optional<UserKnowledgeInfo> findById(String id) {
        return springDataRepository.findById(id);
    }

    @Override
    public List<UserKnowledgeInfo> findByUserId(String userId) {
        return springDataRepository.findByUserId(userId);
    }

    @Override
    public void deleteById(String id) {
        springDataRepository.deleteById(id);
    }
}
