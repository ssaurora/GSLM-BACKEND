package com.datascenecontainer.scene.domain.analysis.repository;

import com.datascenecontainer.scene.domain.analysis.model.AnalysisScene;

public interface AnalysisSceneRepository {
    void save(AnalysisScene scene);
    void update(AnalysisScene scene);
    void delete(String id);
    AnalysisScene findById(String id);
}
