package com.datascenecontainer.scene.domain.registry.model;

import com.datascenecontainer.scene.domain.shared.SceneType;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class SceneRegistry {
    private String id;
    private String name;
    private SceneType type;
    private String thumbnail;
    private String createdUser;
    private Long editCount;
    private String createdTime;
    private String updatedTime;
    private Boolean isLocked;
    private Integer permissionRange;
}
