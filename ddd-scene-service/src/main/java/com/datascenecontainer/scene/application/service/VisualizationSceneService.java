package com.datascenecontainer.scene.application.service;

import com.datascenecontainer.scene.domain.visualization.model.VisualizationScene;
import com.datascenecontainer.scene.domain.visualization.repository.VisualizationSceneRepository;
import org.springframework.stereotype.Service;

@Service
public class VisualizationSceneService {

    private final VisualizationSceneRepository repository;

    public VisualizationSceneService(VisualizationSceneRepository repository) {
        this.repository = repository;
    }

    public VisualizationScene getScene(String id) {
        return repository.findById(id);
    }

    public void saveScene(VisualizationScene scene) {
        if (repository.findById(scene.getId()) != null) {
            repository.update(scene);
        } else {
            repository.save(scene);
        }
    }
}
