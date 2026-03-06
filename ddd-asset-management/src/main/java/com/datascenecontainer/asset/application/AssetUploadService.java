package com.datascenecontainer.asset.application;

import java.util.Map;

public interface AssetUploadService {
    UploadTaskInfo getTaskInfo(String userId, String identifier);

    UploadTaskInfo initTask(
            String userId,
            String identifier,
            Long totalSize,
            Long chunkSize,
            String fileName,
            String objectName,
            String fileId
    );

    String genPreSignUploadUrl(String bucket, String objectKey, Map<String, String> params);

    void merge(String userId, String identifier);

    void mergeByTaskId(String userId, String identifier, String taskId);
}
