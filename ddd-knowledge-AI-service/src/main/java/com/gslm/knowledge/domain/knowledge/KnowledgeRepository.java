package com.gslm.knowledge.domain.knowledge;

import java.util.Optional;
import java.util.List;

public interface KnowledgeRepository {
    UserKnowledgeInfo save(UserKnowledgeInfo info);
    Optional<UserKnowledgeInfo> findById(String id);
    List<UserKnowledgeInfo> findByUserId(String userId);
    void deleteById(String id);
}
