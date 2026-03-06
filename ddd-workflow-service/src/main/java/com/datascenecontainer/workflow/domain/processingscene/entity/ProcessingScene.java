package com.datascenecontainer.workflow.domain.processingscene.entity;

import lombok.Getter;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@ToString
public class ProcessingScene {
    private String id;
    private String name; // Redundant with Registry, but useful for self-containment
    private String description;
    
    // Core Business Logic: Data Pipeline
    private List<ProcessingNode> inputs;
    private List<ProcessingNode> outputs;
    private List<ProcessingNode> options;
    
    // The raw execution graph or configuration
    private String pipelineJson;
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public ProcessingScene(String id, String name, String description, List<ProcessingNode> inputs, List<ProcessingNode> outputs, List<ProcessingNode> options, String pipelineJson) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.inputs = inputs;
        this.outputs = outputs;
        this.options = options;
        this.pipelineJson = pipelineJson;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    // Reconstruct
    public ProcessingScene(String id, String name, String description, List<ProcessingNode> inputs, List<ProcessingNode> outputs, List<ProcessingNode> options, String pipelineJson, LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.inputs = inputs;
        this.outputs = outputs;
        this.options = options;
        this.pipelineJson = pipelineJson;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public void updatePipeline(String newPipelineJson, List<ProcessingNode> newInputs, List<ProcessingNode> newOutputs) {
        this.pipelineJson = newPipelineJson;
        this.inputs = newInputs;
        this.outputs = newOutputs;
        this.updateTime = LocalDateTime.now();
    }
}
