package com.gslm.geospatial.application.service;

import cn.hutool.core.util.IdUtil;
import com.gslm.geospatial.application.command.SubmitTaskCommand;
import com.gslm.geospatial.domain.adapter.AnalysisExecutor;
import com.gslm.geospatial.domain.adapter.CatalogServicePort;
import com.gslm.geospatial.domain.adapter.TaskEventPublisher;
import com.gslm.geospatial.domain.task.*;
import com.gslm.geospatial.domain.tool.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisTaskApplicationService {

    private final AnalysisToolRepository toolRepository;
    private final AnalysisTaskRepository taskRepository;
    private final CatalogServicePort catalogService;
    private final AnalysisExecutor analysisExecutor;
    private final TaskEventPublisher taskEventPublisher;

    // TODO: Inject config for root path if needed, or rely on CatalogService to return full path

    @Transactional
    public AnalysisTask submitTask(SubmitTaskCommand command) {
        // 1. Load Tool
        AnalysisTool tool = toolRepository.findById(command.getToolId())
                .orElseThrow(() -> new IllegalArgumentException("Tool not found: " + command.getToolId()));

        // 2. Validate Parameters
        validateParameters(tool, command.getOptions());

        // 3. Create Output Directory
        String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String catalogName = tool.getName() + "(" + timestamp + ")";
        
        String outputCatalogId;
        try {
            outputCatalogId = catalogService.createDirectory(
                    command.getSceneCatalogId(), 
                    catalogName, 
                    command.getExecutorId()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to create output directory", e);
        }

        String outputCatalogPath = catalogService.getCatalogPath(outputCatalogId);

        // 4. Create Task Aggregate
        TaskExecutor executor = new TaskExecutor(command.getExecutorId(), command.getExecutorName());
        
        TaskParameters params = new TaskParameters();
        params.setInputs(command.getInputs());
        params.setOutputs(command.getOutputs());
        params.setOptions(command.getOptions());
        params.setWorkingDir(outputCatalogPath); // Or catalogId, depends on executor needs

        String taskId = IdUtil.randomUUID();
        AnalysisTask task = new AnalysisTask(
                taskId,
                executor,
                tool.getId(),
                tool.getName(),
                params,
                "Task for " + tool.getName()
        );
        
        // 5. Save Task
        taskRepository.save(task);
        taskEventPublisher.taskSubmitted(task);

        // 6. Execute Async
        try {
            analysisExecutor.execute(task);
        } catch (Exception e) {
            log.error("Failed to trigger execution", e);
            // Don't fail the request, but maybe update status? 
            // The executor should handle async failures ideally.
        }

        return task;
    }

    private void validateParameters(AnalysisTool tool, Map<String, Object> options) {
        if (tool.getOptionParams() == null || options == null) return;

        for (ToolParameter param : tool.getOptionParams()) {
            if (!options.containsKey(param.getIdentifier())) {
                if (Boolean.TRUE.equals(param.getIsOptional())) continue;
                // If required and missing? Legacy code didn't strictly check missing required params in the snippet
                // It checked if present.
                continue; 
            }
            
            Object valueObj = options.get(param.getIdentifier());
            if (valueObj == null) continue;
            
            // Basic constraint check (Min/Max for numbers)
            ParameterConstraints constraints = param.getConstraints();
            if (constraints != null) {
                try {
                    double val = Double.parseDouble(valueObj.toString());
                    if (constraints.getMin() != null) {
                        double min = Double.parseDouble(constraints.getMin().toString());
                        if (val < min) {
                            throw new IllegalArgumentException(param.getName() + ": value must be greater than " + min);
                        }
                    }
                    if (constraints.getMax() != null) {
                        double max = Double.parseDouble(constraints.getMax().toString());
                        if (val > max) {
                            throw new IllegalArgumentException(param.getName() + ": value must be less than " + max);
                        }
                    }
                } catch (NumberFormatException e) {
                    // Ignore if not a number
                }
            }
        }
    }
}
