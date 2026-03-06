package com.datascenecontainer.scene.domain.analysis.model;

import lombok.Data;

@Data
public class SceneLog {
    private String taskId;
    private String time;
    private String user;
    private String tool;
    private String status;
}
