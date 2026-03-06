package com.datascenecontainer.workflow.infrastructure.persistence.repository;

import com.alibaba.fastjson.JSON;
import com.datascenecontainer.workflow.domain.processingscene.entity.ProcessingNode;
import com.datascenecontainer.workflow.domain.processingscene.entity.ProcessingScene;
import com.datascenecontainer.workflow.domain.processingscene.repository.ProcessingSceneRepository;
import com.datascenecontainer.workflow.infrastructure.persistence.mapper.ProcessingSceneMapper;
import com.datascenecontainer.workflow.infrastructure.persistence.po.ProcessingScenePO;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class ProcessingSceneRepositoryImpl implements ProcessingSceneRepository {

    private final ProcessingSceneMapper mapper;

    public ProcessingSceneRepositoryImpl(ProcessingSceneMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(ProcessingScene entity) {
        ProcessingScenePO po = toPO(entity);
        mapper.insert(po);
    }

    @Override
    public void update(ProcessingScene entity) {
        ProcessingScenePO po = toPO(entity);
        mapper.update(po);
    }

    @Override
    public void delete(String id) {
        mapper.deleteById(id);
    }

    @Override
    public Optional<ProcessingScene> findById(String id) {
        ProcessingScenePO po = mapper.selectById(id);
        return Optional.ofNullable(po).map(this::toEntity);
    }

    private ProcessingScenePO toPO(ProcessingScene entity) {
        ProcessingScenePO po = new ProcessingScenePO();
        po.setId(entity.getId());
        po.setName(entity.getName());
        po.setDescription(entity.getDescription());
        po.setPipelineJson(entity.getPipelineJson());
        po.setInputsJson(JSON.toJSONString(entity.getInputs()));
        po.setOutputsJson(JSON.toJSONString(entity.getOutputs()));
        po.setOptionsJson(JSON.toJSONString(entity.getOptions()));
        po.setCreateTime(entity.getCreateTime());
        po.setUpdateTime(entity.getUpdateTime());
        return po;
    }

    private ProcessingScene toEntity(ProcessingScenePO po) {
        List<ProcessingNode> inputs = parseNodes(po.getInputsJson());
        List<ProcessingNode> outputs = parseNodes(po.getOutputsJson());
        List<ProcessingNode> options = parseNodes(po.getOptionsJson());

        return new ProcessingScene(
                po.getId(),
                po.getName(),
                po.getDescription(),
                inputs,
                outputs,
                options,
                po.getPipelineJson(),
                po.getCreateTime(),
                po.getUpdateTime()
        );
    }

    private List<ProcessingNode> parseNodes(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }
        return JSON.parseArray(json, ProcessingNode.class);
    }
}
