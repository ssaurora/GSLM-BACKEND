package com.datascenecontainer.asset.testdoubles;

import com.datascenecontainer.asset.domain.model.SysUploadTask;
import com.datascenecontainer.asset.domain.port.UploadTaskRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryUploadTaskRepository implements UploadTaskRepository {
    private static class TaskState {
        private final SysUploadTask task;
        private volatile boolean finished;

        private TaskState(SysUploadTask task, boolean finished) {
            this.task = task;
            this.finished = finished;
        }
    }

    private final Map<String, TaskState> byUploaderAndIdentifier = new ConcurrentHashMap<>();
    private final Map<String, SysUploadTask> byTaskId = new ConcurrentHashMap<>();

    private String key(String uploader, String identifier) {
        return uploader + ":" + identifier;
    }

    @Override
    public SysUploadTask findByTaskId(String taskId) {
        if (taskId == null) {
            return null;
        }
        return byTaskId.get(taskId);
    }

    @Override
    public SysUploadTask findByUploaderAndIdentifier(String uploader, String identifier) {
        TaskState state = byUploaderAndIdentifier.get(key(uploader, identifier));
        return state == null ? null : state.task;
    }

    @Override
    public void save(SysUploadTask task, boolean finished) {
        if (task == null || task.getUploader() == null || task.getFileIdentifier() == null) {
            return;
        }
        byTaskId.put(task.getId(), task);
        byUploaderAndIdentifier.put(key(task.getUploader(), task.getFileIdentifier()), new TaskState(task, finished));
    }

    @Override
    public boolean isFinished(String uploader, String identifier) {
        TaskState state = byUploaderAndIdentifier.get(key(uploader, identifier));
        return state != null && state.finished;
    }

    @Override
    public void markFinished(String uploader, String identifier) {
        TaskState state = byUploaderAndIdentifier.get(key(uploader, identifier));
        if (state != null) {
            state.finished = true;
        }
    }

    @Override
    public List<SysUploadTask> findAllByFileId(String fileId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return byTaskId.values().stream()
                .filter(t -> fileId.equals(t.getFileId()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAllByFileId(String fileId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            return;
        }
        List<String> taskIdsToDelete = byTaskId.values().stream()
                .filter(t -> fileId.equals(t.getFileId()))
                .map(SysUploadTask::getId)
                .collect(Collectors.toList());
        taskIdsToDelete.forEach(byTaskId::remove);
        byUploaderAndIdentifier.entrySet().removeIf(e -> fileId.equals(e.getValue().task.getFileId()));
    }
}
