package com.datascenecontainer.scene.interfaces.web;

import com.datascenecontainer.scene.application.service.VisualizationSceneService;
import com.datascenecontainer.scene.domain.visualization.model.VisualizationScene;
import com.datascenecontainer.scene.interfaces.dto.CommonResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scene/visualization")
public class VisualizationSceneController {

    private final VisualizationSceneService service;

    public VisualizationSceneController(VisualizationSceneService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public CommonResult<VisualizationScene> getScene(@PathVariable String id) {
        return CommonResult.success(service.getScene(id));
    }

    @PostMapping("/save")
    public CommonResult<String> saveScene(@RequestBody VisualizationScene scene) {
        service.saveScene(scene);
        return CommonResult.success("保存成功");
    }
}
