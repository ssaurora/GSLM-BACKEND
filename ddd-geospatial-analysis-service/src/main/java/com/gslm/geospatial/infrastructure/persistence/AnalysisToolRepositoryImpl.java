package com.gslm.geospatial.infrastructure.persistence;

import com.gslm.geospatial.domain.tool.AnalysisTool;
import com.gslm.geospatial.domain.tool.AnalysisToolRepository;
import com.gslm.geospatial.infrastructure.persistence.mongo.SpringDataAnalysisToolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AnalysisToolRepositoryImpl implements AnalysisToolRepository {

    private final SpringDataAnalysisToolRepository springDataRepository;

    @Override
    public AnalysisTool save(AnalysisTool tool) {
        return springDataRepository.save(tool);
    }

    @Override
    public Optional<AnalysisTool> findById(String id) {
        return springDataRepository.findById(id);
    }

    @Override
    public void deleteById(String id) {
        springDataRepository.deleteById(id);
    }
}
