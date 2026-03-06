package com.datascenecontainer.scene.domain.analysis.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class AnalysisContext {
    private Map<String, Object> variables = new HashMap<>();
}
