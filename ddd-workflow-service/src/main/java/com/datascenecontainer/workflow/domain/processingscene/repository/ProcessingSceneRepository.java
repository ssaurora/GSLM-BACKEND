package com.datascenecontainer.workflow.domain.processingscene.repository;

import com.datascenecontainer.workflow.domain.processingscene.entity.ProcessingScene;
import java.util.Optional;

public interface ProcessingSceneRepository {
    void save(ProcessingScene processingScene);
    void update(ProcessingScene processingScene);
    void delete(String id);
    Optional<ProcessingScene> findById(String id);
}
