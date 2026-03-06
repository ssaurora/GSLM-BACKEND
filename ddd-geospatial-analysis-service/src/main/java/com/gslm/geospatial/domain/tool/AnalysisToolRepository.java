package com.gslm.geospatial.domain.tool;

import java.util.Optional;

public interface AnalysisToolRepository {
    AnalysisTool save(AnalysisTool tool);
    Optional<AnalysisTool> findById(String id);
    void deleteById(String id);
}
