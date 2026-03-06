package com.datascenecontainer.workflow.infrastructure.persistence.po;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SceneRegistryPO {
    private String id;
    private String name;
    private String type; // Enum string
    private String ownerId;
    private String entryRef;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
