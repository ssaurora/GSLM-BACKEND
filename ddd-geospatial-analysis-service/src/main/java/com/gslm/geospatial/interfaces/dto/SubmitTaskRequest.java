package com.gslm.geospatial.interfaces.dto;

import lombok.Data;
import java.util.Map;

@Data
public class SubmitTaskRequest {
    private String toolId;
    private String sceneCatalogId;
    private String executorId; // Might be inferred from token in real system
    
    private Map<String, String> input;
    private Map<String, String> output;
    private Map<String, Object> options;
}
