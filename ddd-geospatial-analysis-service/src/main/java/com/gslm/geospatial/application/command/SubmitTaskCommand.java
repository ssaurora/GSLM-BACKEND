package com.gslm.geospatial.application.command;

import lombok.Data;
import java.util.Map;

@Data
public class SubmitTaskCommand {
    private String toolId;
    private String executorId; // User ID
    private String executorName;
    private String sceneCatalogId; // Parent directory
    
    // Parameters
    private Map<String, String> inputs;
    private Map<String, String> outputs;
    private Map<String, Object> options;
}
