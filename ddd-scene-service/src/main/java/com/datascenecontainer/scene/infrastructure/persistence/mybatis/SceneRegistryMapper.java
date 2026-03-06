package com.datascenecontainer.scene.infrastructure.persistence.mybatis;

import com.datascenecontainer.scene.domain.registry.model.SceneRegistry;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SceneRegistryMapper {
    void insert(SceneRegistry sceneRegistry);
    void update(SceneRegistry sceneRegistry);
    void deleteById(String id);
    SceneRegistry selectById(String id);
    List<SceneRegistry> selectList(@Param("userId") String userId, @Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
    long countList(@Param("userId") String userId, @Param("keyword") String keyword);
}
