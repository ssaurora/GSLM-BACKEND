package com.datascenecontainer.scene.domain.registry.repository;

import com.datascenecontainer.scene.domain.registry.model.SceneRegistry;
import com.datascenecontainer.scene.domain.shared.PageInfo;

import java.util.List;

public interface SceneRegistryRepository {
    void save(SceneRegistry sceneRegistry);
    void update(SceneRegistry sceneRegistry);
    void delete(String id);
    SceneRegistry findById(String id);
    PageInfo<SceneRegistry> findList(String userId, String keyword, int pageIndex, int pageSize);
    List<SceneRegistry> findAllByUserId(String userId);
}
