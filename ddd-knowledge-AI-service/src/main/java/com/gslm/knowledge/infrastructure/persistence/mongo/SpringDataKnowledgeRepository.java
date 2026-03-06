package com.gslm.knowledge.infrastructure.persistence.mongo;

import com.gslm.knowledge.domain.knowledge.UserKnowledgeInfo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SpringDataKnowledgeRepository extends MongoRepository<UserKnowledgeInfo, String> {
    List<UserKnowledgeInfo> findByUserId(String userId);
}
