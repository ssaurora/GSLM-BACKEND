package com.datascenecontainer.asset.application.impl;

import com.datascenecontainer.asset.application.AssetUploadService;
import com.datascenecontainer.asset.application.UploadTaskInfo;
import com.datascenecontainer.asset.domain.common.NotFoundException;
import com.datascenecontainer.asset.domain.common.ValidationException;
import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.model.AssetStatus;
import com.datascenecontainer.asset.domain.model.SysUploadTask;
import com.datascenecontainer.asset.domain.port.AssetRepository;
import com.datascenecontainer.asset.domain.port.ObjectStorage;
import com.datascenecontainer.asset.domain.port.UploadTaskRepository;
import com.datascenecontainer.asset.domain.vo.AssetId;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class AssetUploadApplicationServiceImpl implements AssetUploadService {
    private final UploadTaskRepository uploadTaskRepository;
    private final AssetRepository assetRepository;
    private final ObjectStorage objectStorage;

    private final String bucketName = "asset-bucket";

    public AssetUploadApplicationServiceImpl(UploadTaskRepository uploadTaskRepository,
                                             AssetRepository assetRepository,
                                             ObjectStorage objectStorage) {
        this.uploadTaskRepository = uploadTaskRepository;
        this.assetRepository = assetRepository;
        this.objectStorage = objectStorage;
    }

    @Override
    public UploadTaskInfo getTaskInfo(String userId, String identifier) {
        String normalizedUserId = userId == null ? null : userId.trim();
        String normalizedIdentifier = identifier == null ? null : identifier.trim();
        SysUploadTask task = uploadTaskRepository.findByUploaderAndIdentifier(normalizedUserId, normalizedIdentifier);
        if (task == null) {
            return new UploadTaskInfo().setFinished(false).setPath(null).setTask(null);
        }
        boolean finished = uploadTaskRepository.isFinished(normalizedUserId, normalizedIdentifier);
        return new UploadTaskInfo()
                .setFinished(finished)
                .setPath(objectStorage.getPath(task.getBucketName(), task.getObjectKey()))
                .setTask(task);
    }

    @Override
    public UploadTaskInfo initTask(
            String userId,
            String identifier,
            Long totalSize,
            Long chunkSize,
            String fileName,
            String objectName,
            String fileId
    ) {
        String normalizedUserId = userId == null ? null : userId.trim();
        String normalizedIdentifier = identifier == null ? null : identifier.trim();
        String normalizedFileName = fileName == null ? null : fileName.trim();
        String normalizedObjectName = objectName == null ? null : objectName.trim();
        String normalizedFileId = fileId == null ? null : fileId.trim();

        if (normalizedUserId == null || normalizedUserId.isEmpty()) {
            throw new ValidationException("上传用户不能为空");
        }
        if (normalizedIdentifier == null || normalizedIdentifier.isEmpty()) {
            throw new ValidationException("文件标识不能为空");
        }
        if (normalizedFileName == null || normalizedFileName.isEmpty()) {
            throw new ValidationException("文件名称不能为空");
        }
        String finalFileId = (normalizedFileId == null || normalizedFileId.isEmpty())
                ? UUID.randomUUID().toString().replace("-", "")
                : normalizedFileId;
        String objectKey = (normalizedObjectName == null || normalizedObjectName.isEmpty())
                ? normalizedUserId + "/" + UUID.randomUUID() + "_" + normalizedFileName
                : normalizedObjectName;
        long totalSizeValue = totalSize == null ? 0L : totalSize;
        long chunkSizeValue = chunkSize == null || chunkSize <= 0 ? 1L : chunkSize;
        int chunkNum = (int) ((totalSizeValue + chunkSizeValue - 1) / chunkSizeValue);

        String uploadId = objectStorage.createMultipartUpload(bucketName, objectKey);
        SysUploadTask taskRecord = new SysUploadTask()
                .setId(UUID.randomUUID().toString())
                .setUploadId(uploadId)
                .setFileId(finalFileId)
                .setFileIdentifier(normalizedIdentifier)
                .setFileName(normalizedFileName)
                .setBucketName(bucketName)
                .setObjectKey(objectKey)
                .setTotalSize(totalSizeValue)
                .setChunkSize(chunkSizeValue)
                .setChunkNum(chunkNum)
                .setUploader(normalizedUserId);
        uploadTaskRepository.save(taskRecord, false);
        SysUploadTask persistedTaskRecord = uploadTaskRepository.findByUploaderAndIdentifier(normalizedUserId, normalizedIdentifier);
        if (persistedTaskRecord != null) {
            taskRecord = persistedTaskRecord;
        }

        AssetId assetId = new AssetId(taskRecord.getFileId());
        Asset asset = assetRepository.find(assetId);
        if (asset == null) {
            asset = new Asset(assetId);
        }

        String now = String.valueOf(new Date().getTime());
        asset.hydrateFromPersistence(
                AssetStatus.UPLOADING,
                asset.getTags(),
                taskRecord.getFileIdentifier(),
                taskRecord.getFileName(),
                suffixOf(taskRecord.getFileName()),
                totalSizeValue,
                asset.getPreviewCount(),
                asset.getDownloadCount(),
                asset.getPublishCount(),
                asset.getOwnerCount(),
                asset.getEnablePublish(),
                asset.getIsPublic(),
                asset.getPerms(),
                taskRecord.getBucketName(),
                taskRecord.getObjectKey(),
                normalizedUserId,
                Objects.requireNonNullElse(asset.getCreatedTime(), now),
                now
        );
        assetRepository.save(asset);
        return new UploadTaskInfo()
                .setFinished(false)
                .setPath(objectStorage.getPath(taskRecord.getBucketName(), taskRecord.getObjectKey()))
                .setTask(taskRecord);
    }

    @Override
    public String genPreSignUploadUrl(String bucket, String objectKey, Map<String, String> params) {
        return objectStorage.genPreSignUploadUrl(bucket, objectKey, params);
    }

    @Override
    public void merge(String userId, String identifier) {
        String normalizedUserId = userId == null ? null : userId.trim();
        String normalizedIdentifier = identifier == null ? null : identifier.trim();
        SysUploadTask task = uploadTaskRepository.findByUploaderAndIdentifier(normalizedUserId, normalizedIdentifier);
        if (task == null) {
            throw new NotFoundException("分片任务不存在");
        }
        
        // Complete multipart upload in storage if uploadId exists
        if (task.getUploadId() != null && !task.getUploadId().isEmpty()) {
            objectStorage.completeMultipartUpload(task.getBucketName(), task.getObjectKey(), task.getUploadId());
        }

        uploadTaskRepository.markFinished(task.getUploader(), task.getFileIdentifier());
        if (task.getFileId() != null && !task.getFileId().trim().isEmpty()) {
            AssetId assetId = new AssetId(task.getFileId());
            Asset asset = assetRepository.find(assetId);
            if (asset == null) {
                asset = new Asset(assetId);
            }
            if (asset.getStatus() == AssetStatus.UPLOADING) {
                asset.completeUpload();
                String now = String.valueOf(new Date().getTime());
                asset.updateFileMetadata(asset.getMd5(), asset.getFileName(), asset.getFileSuffix(), asset.getSize(), now);
                assetRepository.save(asset);
            }
        }
    }

    @Override
    public void mergeByTaskId(String userId, String identifier, String taskId) {
        String normalizedUserId = userId == null ? null : userId.trim();
        String normalizedIdentifier = identifier == null ? null : identifier.trim();
        String normalizedTaskId = taskId == null ? null : taskId.trim();

        if (normalizedUserId == null || normalizedUserId.isEmpty()) {
            throw new ValidationException("上传用户不能为空");
        }
        if (normalizedIdentifier == null || normalizedIdentifier.isEmpty()) {
            throw new ValidationException("文件标识不能为空");
        }
        if (normalizedTaskId == null || normalizedTaskId.isEmpty()) {
            throw new ValidationException("上传任务不存在");
        }

        SysUploadTask task = uploadTaskRepository.findByTaskId(normalizedTaskId);
        if (task == null) {
            throw new NotFoundException("上传任务不存在");
        }
        if (task.getUploader() == null || !normalizedUserId.equals(task.getUploader().trim())) {
            throw new ValidationException("上传用户不匹配");
        }
        if (task.getFileIdentifier() == null || !normalizedIdentifier.equals(task.getFileIdentifier().trim())) {
            throw new ValidationException("文件标识不匹配");
        }

        if (task.getUploadId() != null && !task.getUploadId().isEmpty()) {
            objectStorage.completeMultipartUpload(task.getBucketName(), task.getObjectKey(), task.getUploadId());
        }

        uploadTaskRepository.markFinished(task.getUploader(), task.getFileIdentifier());
        if (task.getFileId() != null && !task.getFileId().trim().isEmpty()) {
            AssetId assetId = new AssetId(task.getFileId());
            Asset asset = assetRepository.find(assetId);
            if (asset == null) {
                asset = new Asset(assetId);
            }
            if (asset.getStatus() == AssetStatus.UPLOADING) {
                asset.completeUpload();
                String now = String.valueOf(new Date().getTime());
                asset.updateFileMetadata(asset.getMd5(), asset.getFileName(), asset.getFileSuffix(), asset.getSize(), now);
                assetRepository.save(asset);
            }
        }
    }

    private String suffixOf(String fileName) {
        if (fileName == null) {
            return null;
        }
        int idx = fileName.lastIndexOf('.');
        if (idx < 0 || idx == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(idx + 1);
    }
}
