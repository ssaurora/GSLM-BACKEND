package com.gslm.geospatial.infrastructure.persistence;

import com.gslm.geospatial.domain.task.AnalysisTask;
import com.gslm.geospatial.domain.task.AnalysisTaskRepository;
import com.gslm.geospatial.infrastructure.persistence.mongo.SpringDataAnalysisTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AnalysisTaskRepositoryImpl implements AnalysisTaskRepository {

    private final SpringDataAnalysisTaskRepository springDataRepository;

    @Override
    public AnalysisTask save(AnalysisTask task) {
        return springDataRepository.save(task);
    }

    @Override
    public Optional<AnalysisTask> findById(String id) {
        return springDataRepository.findById(id);
    }
}
