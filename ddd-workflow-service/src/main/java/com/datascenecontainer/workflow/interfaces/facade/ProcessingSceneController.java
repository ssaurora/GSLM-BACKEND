package com.datascenecontainer.workflow.interfaces.facade;

import com.datascenecontainer.workflow.domain.processingscene.entity.ProcessingScene;
import com.datascenecontainer.workflow.domain.processingscene.repository.ProcessingSceneRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dsc-processing-scene")
public class ProcessingSceneController {

    private final ProcessingSceneRepository processingSceneRepository;

    public ProcessingSceneController(ProcessingSceneRepository processingSceneRepository) {
        this.processingSceneRepository = processingSceneRepository;
    }

    @GetMapping("/{id}")
    public ProcessingScene getProcessingScene(@PathVariable String id) {
        return processingSceneRepository.findById(id).orElse(null);
    }
    
    // Add update endpoint
    @PutMapping("/{id}")
    public void updateProcessingScene(@PathVariable String id, @RequestBody ProcessingScene scene) {
        // Simple update for now. Ideally should use a Command and Domain Method.
        processingSceneRepository.findById(id).ifPresent(existing -> {
            existing.updatePipeline(scene.getPipelineJson(), scene.getInputs(), scene.getOutputs());
            processingSceneRepository.update(existing);
        });
    }
}
