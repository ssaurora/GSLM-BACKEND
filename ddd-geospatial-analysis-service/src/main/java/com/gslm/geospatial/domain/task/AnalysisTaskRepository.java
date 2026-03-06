package com.gslm.geospatial.domain.task;

import java.util.Optional;

public interface AnalysisTaskRepository {
    AnalysisTask save(AnalysisTask task);
    Optional<AnalysisTask> findById(String id);
}
