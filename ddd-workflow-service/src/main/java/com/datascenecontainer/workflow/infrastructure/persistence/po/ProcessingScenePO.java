package com.datascenecontainer.workflow.infrastructure.persistence.po;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessingScenePO {
    private String id;
    private String name;
    private String description;
    private String pipelineJson;
    private String inputsJson; // JSON array of nodes
    private String outputsJson; // JSON array of nodes
    private String optionsJson; // JSON array of nodes
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
