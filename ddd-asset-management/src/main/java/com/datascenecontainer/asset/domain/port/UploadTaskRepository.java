package com.datascenecontainer.asset.domain.port;

import com.datascenecontainer.asset.domain.model.SysUploadTask;

import java.util.List;

public interface UploadTaskRepository {
    SysUploadTask findByTaskId(String taskId);

    SysUploadTask findByUploaderAndIdentifier(String uploader, String identifier);

    void save(SysUploadTask task, boolean finished);

    boolean isFinished(String uploader, String identifier);

    void markFinished(String uploader, String identifier);

    List<SysUploadTask> findAllByFileId(String fileId);

    void deleteAllByFileId(String fileId);
}
