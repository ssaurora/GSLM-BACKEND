package com.gslm.geospatial.domain.adapter;

import com.gslm.geospatial.domain.task.AnalysisTask;

public interface AnalysisExecutor {
    /**
     * Asynchronously executes the analysis task.
     * @param task The task to execute
     */
    void execute(AnalysisTask task);
}
