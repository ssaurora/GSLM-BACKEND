package com.gslm.geospatial.infrastructure.adapter;

import com.gslm.geospatial.domain.adapter.TaskEventPublisher;
import com.gslm.geospatial.domain.task.AnalysisTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NoopTaskEventPublisher implements TaskEventPublisher {
    @Override
    public void taskSubmitted(AnalysisTask task) {
        log.info("Task submitted: {}", task.getId());
    }

    @Override
    public void taskCompleted(AnalysisTask task) {
        log.info("Task completed: {}", task.getId());
    }

    @Override
    public void taskFailed(AnalysisTask task) {
        log.info("Task failed: {}", task.getId());
    }
}
