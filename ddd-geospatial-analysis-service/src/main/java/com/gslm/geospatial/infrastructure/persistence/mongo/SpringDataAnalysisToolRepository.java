package com.gslm.geospatial.infrastructure.persistence.mongo;

import com.gslm.geospatial.domain.tool.AnalysisTool;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataAnalysisToolRepository extends MongoRepository<AnalysisTool, String> {
}
