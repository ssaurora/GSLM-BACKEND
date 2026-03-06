package com.datascenecontainer.workflow.domain.sceneregistry.entity;

import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * SceneRegistry Aggregate Root
 * Acts as an index for all scenes.
 */
@Getter
@ToString
public class SceneRegistry {
    private String id;
    private String name;
    private SceneType type;
    private String ownerId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    /**
     * Reference to the specific scene aggregate ID (e.g., VisualizationSceneId, ProcessingSceneId)
     */
    private String entryRef;

    public SceneRegistry(String id, String name, SceneType type, String ownerId, String entryRef) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.ownerId = ownerId;
        this.entryRef = entryRef;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    // Reconstruct from persistence
    public SceneRegistry(String id, String name, SceneType type, String ownerId, String entryRef, LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.ownerId = ownerId;
        this.entryRef = entryRef;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public void rename(String newName) {
        this.name = newName;
        this.updateTime = LocalDateTime.now();
    }

    public void updateEntryRef(String newEntryRef) {
        this.entryRef = newEntryRef;
        this.updateTime = LocalDateTime.now();
    }
}
