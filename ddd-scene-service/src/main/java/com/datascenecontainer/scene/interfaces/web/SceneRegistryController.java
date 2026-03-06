package com.datascenecontainer.scene.interfaces.web;

import com.datascenecontainer.scene.application.service.SceneRegistryService;
import com.datascenecontainer.scene.domain.registry.model.SceneRegistry;
import com.datascenecontainer.scene.domain.shared.PageInfo;
import com.datascenecontainer.scene.interfaces.dto.CommonResult;
import com.datascenecontainer.scene.interfaces.web.dto.CreateSceneDTO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scene/registry")
public class SceneRegistryController {

    private final SceneRegistryService service;

    public SceneRegistryController(SceneRegistryService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public CommonResult<SceneRegistry> createScene(@RequestBody CreateSceneDTO dto) {
        return CommonResult.success(service.createScene(dto));
    }

    @GetMapping("/list")
    public CommonResult<PageInfo<SceneRegistry>> getList(@RequestParam("userId") String userId,
                                                         @RequestParam(name = "keyword", defaultValue = "") String keyword,
                                                         @RequestParam(name = "pageIndex", defaultValue = "1") int pageIndex,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
        return CommonResult.success(service.getSceneList(userId, keyword, pageIndex, pageSize));
    }

    @DeleteMapping("/delete/{sceneId}")
    public CommonResult<String> deleteScene(@RequestParam("userId") String userId, @PathVariable("sceneId") String sceneId) {
        service.deleteScene(userId, sceneId);
        return CommonResult.success("删除成功");
    }
}
