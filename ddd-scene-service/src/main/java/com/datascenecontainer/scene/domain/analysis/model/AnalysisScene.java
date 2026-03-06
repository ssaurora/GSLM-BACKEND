package com.datascenecontainer.scene.domain.analysis.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class AnalysisScene {
    private String id;
    private String rootCatalogId;
    private List<SceneLog> logs;
    private List<SceneChat> chatLogs;
    private List<DatasetRef> datasets;
    private List<AnalysisModelRef> models;
    private AnalysisContext context;
}
