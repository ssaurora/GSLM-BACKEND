package com.gslm.geospatial.infrastructure.adapter;

import com.gslm.geospatial.domain.adapter.AnalysisExecutor;
import com.gslm.geospatial.domain.adapter.TaskEventPublisher;
import com.gslm.geospatial.domain.task.AnalysisTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class MockAnalysisExecutor implements AnalysisExecutor {

    private final TaskEventPublisher taskEventPublisher;

    public MockAnalysisExecutor(TaskEventPublisher taskEventPublisher) {
        this.taskEventPublisher = taskEventPublisher;
    }

    @Override
    public void execute(AnalysisTask task) {
        log.info("Mock executing task: {} with tool: {}", task.getId(), task.getToolName());
        
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(2000); // Simulate work
                log.info("Task {} execution finished successfully", task.getId());
                taskEventPublisher.taskCompleted(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
