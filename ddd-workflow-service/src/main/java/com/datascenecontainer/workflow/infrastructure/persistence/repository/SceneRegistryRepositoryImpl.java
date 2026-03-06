package com.datascenecontainer.workflow.infrastructure.persistence.repository;

import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneRegistry;
import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneType;
import com.datascenecontainer.workflow.domain.sceneregistry.repository.SceneRegistryRepository;
import com.datascenecontainer.workflow.infrastructure.persistence.mapper.SceneRegistryMapper;
import com.datascenecontainer.workflow.infrastructure.persistence.po.SceneRegistryPO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class SceneRegistryRepositoryImpl implements SceneRegistryRepository {

    private final SceneRegistryMapper mapper;

    public SceneRegistryRepositoryImpl(SceneRegistryMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(SceneRegistry entity) {
        SceneRegistryPO po = toPO(entity);
        mapper.insert(po);
    }

    @Override
    public void update(SceneRegistry entity) {
        SceneRegistryPO po = toPO(entity);
        mapper.update(po);
    }

    @Override
    public void delete(String id) {
        mapper.deleteById(id);
    }

    @Override
    public Optional<SceneRegistry> findById(String id) {
        SceneRegistryPO po = mapper.selectById(id);
        return Optional.ofNullable(po).map(this::toEntity);
    }

    @Override
    public List<SceneRegistry> findByOwnerId(String ownerId) {
        return mapper.selectByOwnerId(ownerId).stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<SceneRegistry> findAll() {
        return mapper.selectAll().stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    private SceneRegistryPO toPO(SceneRegistry entity) {
        SceneRegistryPO po = new SceneRegistryPO();
        po.setId(entity.getId());
        po.setName(entity.getName());
        po.setType(entity.getType().name());
        po.setOwnerId(entity.getOwnerId());
        po.setEntryRef(entity.getEntryRef());
        po.setCreateTime(entity.getCreateTime());
        po.setUpdateTime(entity.getUpdateTime());
        return po;
    }

    private SceneRegistry toEntity(SceneRegistryPO po) {
        return new SceneRegistry(
                po.getId(),
                po.getName(),
                SceneType.valueOf(po.getType()),
                po.getOwnerId(),
                po.getEntryRef(),
                po.getCreateTime(),
                po.getUpdateTime()
        );
    }
}
