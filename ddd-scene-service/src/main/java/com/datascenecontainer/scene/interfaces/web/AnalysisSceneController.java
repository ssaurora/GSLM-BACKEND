package com.datascenecontainer.scene.interfaces.web;

import com.datascenecontainer.scene.application.service.AnalysisSceneService;
import com.datascenecontainer.scene.domain.analysis.model.AnalysisScene;
import com.datascenecontainer.scene.interfaces.dto.CommonResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scene/analysis")
public class AnalysisSceneController {

    private final AnalysisSceneService service;

    public AnalysisSceneController(AnalysisSceneService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public CommonResult<AnalysisScene> getScene(@PathVariable String id) {
        return CommonResult.success(service.getScene(id));
    }

    @PostMapping("/save")
    public CommonResult<String> saveScene(@RequestBody AnalysisScene scene) {
        service.saveScene(scene);
        return CommonResult.success("保存成功");
    }
}
