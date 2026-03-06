package com.gslm.knowledge.application.command;

import lombok.Data;

@Data
public class StartChatCommand {
    private String userId;
    private String sceneId;
    private String modelName;
    private String prompt;
    private boolean useRag; // Flag to enable/disable RAG
}
