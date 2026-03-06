package com.datascenecontainer.workflow.interfaces.facade;

import com.datascenecontainer.workflow.application.service.SceneManagementService;
import com.datascenecontainer.workflow.interfaces.dto.CreateSceneCmd;
import com.datascenecontainer.workflow.interfaces.dto.SceneSummaryDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dsc-scene")
public class SceneController {

    private final SceneManagementService sceneManagementService;

    public SceneController(SceneManagementService sceneManagementService) {
        this.sceneManagementService = sceneManagementService;
    }

    @PostMapping("/create")
    public String createScene(@RequestBody CreateSceneCmd cmd) {
        return sceneManagementService.createScene(cmd);
    }

    @GetMapping("/list")
    public List<SceneSummaryDTO> listScenes(@RequestParam String ownerId) {
        return sceneManagementService.listScenes(ownerId);
    }
    
    @DeleteMapping("/{id}")
    public void deleteScene(@PathVariable String id) {
        sceneManagementService.deleteScene(id);
    }
}
