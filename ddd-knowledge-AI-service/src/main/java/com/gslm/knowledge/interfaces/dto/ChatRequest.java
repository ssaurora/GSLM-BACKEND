package com.gslm.knowledge.interfaces.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String userId;
    private String sceneId;
    private String prompt;
    private String modelName = "llama3:8b";
    private boolean useRag = true;
}
