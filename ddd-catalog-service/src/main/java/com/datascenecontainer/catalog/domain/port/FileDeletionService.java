package com.datascenecontainer.catalog.domain.port;

public interface FileDeletionService {
    void delete(String userId, String catalogId, String fileId);
}
