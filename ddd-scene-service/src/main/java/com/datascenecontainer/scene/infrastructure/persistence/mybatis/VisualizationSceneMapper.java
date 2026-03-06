package com.datascenecontainer.scene.infrastructure.persistence.mybatis;

import com.datascenecontainer.scene.domain.visualization.model.VisualizationScene;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VisualizationSceneMapper {
    void insert(VisualizationScene scene);
    void update(VisualizationScene scene);
    void deleteById(String id);
    VisualizationScene selectById(String id);
}
