package com.gslm.geospatial.interfaces.web;

import com.gslm.geospatial.application.command.SubmitTaskCommand;
import com.gslm.geospatial.application.service.AnalysisTaskApplicationService;
import com.gslm.geospatial.domain.task.AnalysisTask;
import com.gslm.geospatial.interfaces.dto.SubmitTaskRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analysis/tasks")
@Tag(name = "Analysis Task Management", description = "APIs for submitting and monitoring analysis tasks")
@RequiredArgsConstructor
public class AnalysisTaskController {

    private final AnalysisTaskApplicationService taskService;

    @PostMapping
    @Operation(summary = "Submit a new analysis task")
    public ResponseEntity<AnalysisTask> submitTask(@RequestBody SubmitTaskRequest request) {
        SubmitTaskCommand command = new SubmitTaskCommand();
        command.setToolId(request.getToolId());
        command.setSceneCatalogId(request.getSceneCatalogId());
        command.setExecutorId(request.getExecutorId());
        command.setExecutorName("Unknown"); // Should fetch from User Service
        command.setInputs(request.getInput());
        command.setOutputs(request.getOutput());
        command.setOptions(request.getOptions());

        AnalysisTask task = taskService.submitTask(command);
        return ResponseEntity.ok(task);
    }
}
