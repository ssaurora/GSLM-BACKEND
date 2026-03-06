package com.gslm.geospatial.domain.adapter;

import com.gslm.geospatial.domain.task.AnalysisTask;

public interface TaskEventPublisher {
    void taskSubmitted(AnalysisTask task);
    void taskCompleted(AnalysisTask task);
    void taskFailed(AnalysisTask task);
}
