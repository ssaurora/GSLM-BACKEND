package com.datascenecontainer.workflow.domain.sceneregistry.repository;

import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneRegistry;
import java.util.List;
import java.util.Optional;

public interface SceneRegistryRepository {
    void save(SceneRegistry sceneRegistry);
    void update(SceneRegistry sceneRegistry);
    void delete(String id);
    Optional<SceneRegistry> findById(String id);
    List<SceneRegistry> findByOwnerId(String ownerId);
    List<SceneRegistry> findAll();
}
