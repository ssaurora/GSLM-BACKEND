package com.datascenecontainer.scene.application.service;

import com.datascenecontainer.scene.domain.registry.model.SceneRegistry;
import com.datascenecontainer.scene.domain.registry.repository.SceneRegistryRepository;
import com.datascenecontainer.scene.domain.shared.PageInfo;
import com.datascenecontainer.scene.interfaces.web.dto.CreateSceneDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Service
public class SceneRegistryService {

    private final SceneRegistryRepository repository;

    public SceneRegistryService(SceneRegistryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SceneRegistry createScene(CreateSceneDTO dto) {
        SceneRegistry scene = new SceneRegistry();
        scene.setId(UUID.randomUUID().toString());
        scene.setName(dto.getName());
        scene.setType(dto.getType());
        scene.setCreatedUser(dto.getUserId());
        scene.setThumbnail(dto.getThumbnail());
        scene.setEditCount(0L);
        scene.setIsLocked(false);
        scene.setPermissionRange(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String now = sdf.format(new Date());
        scene.setCreatedTime(now);
        scene.setUpdatedTime(now);

        repository.save(scene);
        
        // TODO: Publish event or call specific domain service to initialize type-specific data
        
        return scene;
    }

    public PageInfo<SceneRegistry> getSceneList(String userId, String keyword, int pageIndex, int pageSize) {
        return repository.findList(userId, keyword, pageIndex, pageSize);
    }

    @Transactional
    public void deleteScene(String userId, String sceneId) {
        SceneRegistry scene = repository.findById(sceneId);
        if (scene != null && scene.getCreatedUser().equals(userId)) {
            repository.delete(sceneId);
            // TODO: Delete specific scene data
        }
    }
}
