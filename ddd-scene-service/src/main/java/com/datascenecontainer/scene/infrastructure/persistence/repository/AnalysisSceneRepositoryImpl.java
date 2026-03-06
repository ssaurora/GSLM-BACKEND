package com.datascenecontainer.scene.infrastructure.persistence.repository;

import com.datascenecontainer.scene.domain.analysis.model.AnalysisScene;
import com.datascenecontainer.scene.domain.analysis.repository.AnalysisSceneRepository;
import com.datascenecontainer.scene.infrastructure.persistence.mybatis.AnalysisSceneMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AnalysisSceneRepositoryImpl implements AnalysisSceneRepository {
    
    private final AnalysisSceneMapper mapper;

    public AnalysisSceneRepositoryImpl(AnalysisSceneMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(AnalysisScene scene) {
        mapper.insert(scene);
    }

    @Override
    public void update(AnalysisScene scene) {
        mapper.update(scene);
    }

    @Override
    public void delete(String id) {
        mapper.deleteById(id);
    }

    @Override
    public AnalysisScene findById(String id) {
        return mapper.selectById(id);
    }
}
