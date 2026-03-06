package com.datascenecontainer.catalog.infrastructure.external;

import com.datascenecontainer.catalog.domain.port.FileDeletionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NoopFileDeletionService implements FileDeletionService {
    private static final Logger logger = LoggerFactory.getLogger(NoopFileDeletionService.class);

    @Override
    public void delete(String userId, String catalogId, String fileId) {
        logger.info("noop delete file userId={} catalogId={} fileId={}", userId, catalogId, fileId);
    }
}
