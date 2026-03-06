package com.gslm.geospatial.infrastructure.persistence.mongo;

import com.gslm.geospatial.domain.task.AnalysisTask;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataAnalysisTaskRepository extends MongoRepository<AnalysisTask, String> {
}
