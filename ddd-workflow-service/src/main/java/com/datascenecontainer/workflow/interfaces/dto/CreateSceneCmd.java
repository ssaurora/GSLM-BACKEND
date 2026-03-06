package com.datascenecontainer.workflow.interfaces.dto;

import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneType;
import lombok.Data;
import java.util.List;

@Data
public class CreateSceneCmd {
    private String name;
    private SceneType type;
    private String ownerId;
    private String description;
    
    // For Processing Scene
    private String pipelineJson;
    // We could add more specific fields here or use a generic map
}
