package com.datascenecontainer.workflow.application.service;

import com.datascenecontainer.workflow.domain.processingscene.entity.ProcessingScene;
import com.datascenecontainer.workflow.domain.processingscene.repository.ProcessingSceneRepository;
import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneRegistry;
import com.datascenecontainer.workflow.domain.sceneregistry.entity.SceneType;
import com.datascenecontainer.workflow.domain.sceneregistry.repository.SceneRegistryRepository;
import com.datascenecontainer.workflow.interfaces.dto.CreateSceneCmd;
import com.datascenecontainer.workflow.interfaces.dto.SceneSummaryDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SceneManagementService {

    private final SceneRegistryRepository sceneRegistryRepository;
    private final ProcessingSceneRepository processingSceneRepository;

    public SceneManagementService(SceneRegistryRepository sceneRegistryRepository, ProcessingSceneRepository processingSceneRepository) {
        this.sceneRegistryRepository = sceneRegistryRepository;
        this.processingSceneRepository = processingSceneRepository;
    }

    @Transactional
    public String createScene(CreateSceneCmd cmd) {
        String registryId = UUID.randomUUID().toString();
        String entryRef = null;

        if (cmd.getType() == SceneType.PROCESSING) {
            // Create Processing Scene
            String processingSceneId = UUID.randomUUID().toString();
            ProcessingScene processingScene = new ProcessingScene(
                    processingSceneId,
                    cmd.getName(),
                    cmd.getDescription(),
                    Collections.emptyList(), // Initial inputs
                    Collections.emptyList(), // Initial outputs
                    Collections.emptyList(), // Initial options
                    cmd.getPipelineJson()
            );
            processingSceneRepository.save(processingScene);
            entryRef = processingSceneId;
        } else {
            // Handle other types or throw error if not supported yet
            // For now, allow creating registry entry without backing scene for other types (or stub)
        }

        SceneRegistry registry = new SceneRegistry(
                registryId,
                cmd.getName(),
                cmd.getType(),
                cmd.getOwnerId(),
                entryRef
        );

        sceneRegistryRepository.save(registry);
        return registryId;
    }

    public List<SceneSummaryDTO> listScenes(String ownerId) {
        return sceneRegistryRepository.findByOwnerId(ownerId).stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }
    
    public void deleteScene(String id) {
        sceneRegistryRepository.findById(id).ifPresent(registry -> {
            // If it's processing, delete the backing scene
            if (registry.getType() == SceneType.PROCESSING && registry.getEntryRef() != null) {
                processingSceneRepository.delete(registry.getEntryRef());
            }
            sceneRegistryRepository.delete(id);
        });
    }

    private SceneSummaryDTO toSummaryDTO(SceneRegistry registry) {
        SceneSummaryDTO dto = new SceneSummaryDTO();
        dto.setId(registry.getId());
        dto.setName(registry.getName());
        dto.setType(registry.getType());
        dto.setOwnerId(registry.getOwnerId());
        dto.setCreateTime(registry.getCreateTime());
        dto.setUpdateTime(registry.getUpdateTime());
        return dto;
    }
}
