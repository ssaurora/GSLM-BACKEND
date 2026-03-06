package com.datascenecontainer.scene.domain.visualization.repository;

import com.datascenecontainer.scene.domain.visualization.model.VisualizationScene;

public interface VisualizationSceneRepository {
    void save(VisualizationScene scene);
    void update(VisualizationScene scene);
    void delete(String id);
    VisualizationScene findById(String id);
}
