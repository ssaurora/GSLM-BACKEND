package com.datascenecontainer.scene.infrastructure.persistence.mybatis;

import com.datascenecontainer.scene.domain.analysis.model.AnalysisScene;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AnalysisSceneMapper {
    void insert(AnalysisScene scene);
    void update(AnalysisScene scene);
    void deleteById(String id);
    AnalysisScene selectById(String id);
}
