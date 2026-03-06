package com.datascenecontainer.workflow.infrastructure.persistence.mapper;

import com.datascenecontainer.workflow.infrastructure.persistence.po.ProcessingScenePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProcessingSceneMapper {
    int insert(ProcessingScenePO po);
    int update(ProcessingScenePO po);
    int deleteById(String id);
    ProcessingScenePO selectById(String id);
}
