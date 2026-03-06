package com.datascenecontainer.scene.infrastructure.persistence.repository;

import com.datascenecontainer.scene.domain.visualization.model.VisualizationScene;
import com.datascenecontainer.scene.domain.visualization.repository.VisualizationSceneRepository;
import com.datascenecontainer.scene.infrastructure.persistence.mybatis.VisualizationSceneMapper;
import org.springframework.stereotype.Repository;

@Repository
public class VisualizationSceneRepositoryImpl implements VisualizationSceneRepository {
    
    private final VisualizationSceneMapper mapper;

    public VisualizationSceneRepositoryImpl(VisualizationSceneMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(VisualizationScene scene) {
        mapper.insert(scene);
    }

    @Override
    public void update(VisualizationScene scene) {
        mapper.update(scene);
    }

    @Override
    public void delete(String id) {
        mapper.deleteById(id);
    }

    @Override
    public VisualizationScene findById(String id) {
        return mapper.selectById(id);
    }
}
