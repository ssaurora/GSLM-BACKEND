package com.datascenecontainer.workflow.interfaces.dto;

import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneType;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SceneSummaryDTO {
    private String id;
    private String name;
    private SceneType type;
    private String ownerId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
