package com.datascenecontainer.scene.application.service;

import com.datascenecontainer.scene.domain.analysis.model.AnalysisScene;
import com.datascenecontainer.scene.domain.analysis.repository.AnalysisSceneRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalysisSceneService {

    private final AnalysisSceneRepository repository;

    public AnalysisSceneService(AnalysisSceneRepository repository) {
        this.repository = repository;
    }

    public AnalysisScene getScene(String id) {
        return repository.findById(id);
    }

    public void saveScene(AnalysisScene scene) {
        if (repository.findById(scene.getId()) != null) {
            repository.update(scene);
        } else {
            repository.save(scene);
        }
    }
}
