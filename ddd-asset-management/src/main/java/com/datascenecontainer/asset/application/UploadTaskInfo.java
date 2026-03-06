package com.datascenecontainer.asset.application;

import com.datascenecontainer.asset.domain.model.SysUploadTask;

public class UploadTaskInfo {
    private boolean finished;
    private String path;
    private SysUploadTask task;

    public boolean isFinished() {
        return finished;
    }

    public UploadTaskInfo setFinished(boolean finished) {
        this.finished = finished;
        return this;
    }

    public String getPath() {
        return path;
    }

    public UploadTaskInfo setPath(String path) {
        this.path = path;
        return this;
    }

    public SysUploadTask getTask() {
        return task;
    }

    public UploadTaskInfo setTask(SysUploadTask task) {
        this.task = task;
        return this;
    }
}
