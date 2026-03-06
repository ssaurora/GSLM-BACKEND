package com.datascenecontainer.scene.interfaces.web.dto;

import com.datascenecontainer.scene.domain.shared.SceneType;
import lombok.Data;

@Data
public class CreateSceneDTO {
    private String name;
    private SceneType type;
    private String userId;
    private String thumbnail;
}
