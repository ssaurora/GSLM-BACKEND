package com.gslm.geospatial.domain.task;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Aggregate Root for Analysis Execution Task
 */
@Getter
@Document(collection = "analysis_tasks")
public class AnalysisTask {

    @Id
    private String id;

    private TaskExecutor executor;
    private String toolId;
    
    // Snapshot of the tool info for history? Or just reference? 
    // Legacy had "targetTool" as JSONObject. We keep toolId for reference, 
    // but maybe we should store the tool name/version too.
    private String toolName;

    private TaskParameters parameters; // Input values

    private TaskStatus status;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    
    private String description;
    
    private String outputDirectory; // Where results are stored

    public AnalysisTask(String id, TaskExecutor executor, String toolId, String toolName, TaskParameters parameters, String description) {
        this.id = id;
        this.executor = executor;
        this.toolId = toolId;
        this.toolName = toolName;
        this.parameters = parameters;
        this.description = description;
        this.status = TaskStatus.PENDING;
        this.startTime = LocalDateTime.now();
    }
    
    public AnalysisTask() {}

    public void start() {
        this.status = TaskStatus.RUNNING;
        this.startTime = LocalDateTime.now();
    }

    public void complete(String outputDirectory) {
        this.status = TaskStatus.SUCCESS;
        this.endTime = LocalDateTime.now();
        this.outputDirectory = outputDirectory;
    }

    public void fail(String errorMessage) {
        this.status = TaskStatus.FAILED;
        this.endTime = LocalDateTime.now();
        // store error message?
    }

    public void cancel() {
        this.status = TaskStatus.CANCELLED;
        this.endTime = LocalDateTime.now();
    }
}
