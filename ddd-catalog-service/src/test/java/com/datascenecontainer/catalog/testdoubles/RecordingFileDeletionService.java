package com.datascenecontainer.catalog.testdoubles;

import com.datascenecontainer.catalog.domain.port.FileDeletionService;

import java.util.ArrayList;
import java.util.List;

public class RecordingFileDeletionService implements FileDeletionService {
    public static class Call {
        public final String userId;
        public final String catalogId;
        public final String fileId;

        public Call(String userId, String catalogId, String fileId) {
            this.userId = userId;
            this.catalogId = catalogId;
            this.fileId = fileId;
        }
    }

    private final List<Call> calls = new ArrayList<>();

    @Override
    public void delete(String userId, String catalogId, String fileId) {
        calls.add(new Call(userId, catalogId, fileId));
    }

    public List<Call> calls() {
        return calls;
    }
}

