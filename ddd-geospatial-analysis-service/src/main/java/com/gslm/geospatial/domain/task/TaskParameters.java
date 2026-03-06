package com.gslm.geospatial.domain.task;

import lombok.Data;
import java.util.Map;

@Data
public class TaskParameters {
    // Maps parameter ID (or identifier) to value
    private Map<String, String> inputs;
    private Map<String, String> outputs; // Desired output filenames?
    private Map<String, Object> options;
    
    // Working directory is usually system assigned, but legacy had it in params
    private String workingDir; 
}
