package com.datascenecontainer.scene.infrastructure.persistence.repository;

import com.datascenecontainer.scene.domain.registry.model.SceneRegistry;
import com.datascenecontainer.scene.domain.registry.repository.SceneRegistryRepository;
import com.datascenecontainer.scene.domain.shared.PageInfo;
import com.datascenecontainer.scene.infrastructure.persistence.mybatis.SceneRegistryMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SceneRegistryRepositoryImpl implements SceneRegistryRepository {

    private final SceneRegistryMapper mapper;

    public SceneRegistryRepositoryImpl(SceneRegistryMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(SceneRegistry sceneRegistry) {
        mapper.insert(sceneRegistry);
    }

    @Override
    public void update(SceneRegistry sceneRegistry) {
        mapper.update(sceneRegistry);
    }

    @Override
    public void delete(String id) {
        mapper.deleteById(id);
    }

    @Override
    public SceneRegistry findById(String id) {
        return mapper.selectById(id);
    }

    @Override
    public PageInfo<SceneRegistry> findList(String userId, String keyword, int pageIndex, int pageSize) {
        int offset = (pageIndex - 1) * pageSize;
        List<SceneRegistry> list = mapper.selectList(userId, keyword, offset, pageSize);
        long total = mapper.countList(userId, keyword);
        return new PageInfo<>(total, list);
    }

    @Override
    public List<SceneRegistry> findAllByUserId(String userId) {
        // Simple implementation reusing list for now or add specific mapper method if needed
        return mapper.selectList(userId, "", 0, 10000); 
    }
}
