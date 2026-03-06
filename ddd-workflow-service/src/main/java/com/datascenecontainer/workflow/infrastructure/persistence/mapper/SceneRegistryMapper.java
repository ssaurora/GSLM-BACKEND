package com.datascenecontainer.workflow.infrastructure.persistence.mapper;

import com.datascenecontainer.workflow.infrastructure.persistence.po.SceneRegistryPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SceneRegistryMapper {
    int insert(SceneRegistryPO po);
    int update(SceneRegistryPO po);
    int deleteById(String id);
    SceneRegistryPO selectById(String id);
    List<SceneRegistryPO> selectByOwnerId(String ownerId);
    List<SceneRegistryPO> selectAll();
}
