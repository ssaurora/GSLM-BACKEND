package com.datascenecontainer.asset.application.impl;

import com.alibaba.fastjson.JSONObject;
import com.datascenecontainer.asset.application.DownloadContent;
import com.datascenecontainer.asset.application.AssetService;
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

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class AssetApplicationServiceImpl implements AssetService {
    private final AssetRepository assetRepository;
    private final UploadTaskRepository uploadTaskRepository;
    private final ObjectStorage objectStorage;

    public AssetApplicationServiceImpl(AssetRepository assetRepository,
                                       UploadTaskRepository uploadTaskRepository,
                                       ObjectStorage objectStorage) {
        this.assetRepository = assetRepository;
        this.uploadTaskRepository = uploadTaskRepository;
        this.objectStorage = objectStorage;
    }

    @Override
    public String completeUpload(String userId, String taskId, String catalogId, boolean isPublic, boolean isUpload) {
        if (taskId == null || taskId.trim().isEmpty()) {
            throw new ValidationException("上传任务不存在");
        }
        SysUploadTask task = uploadTaskRepository.findByTaskId(taskId);
        if (task == null) {
            throw new NotFoundException("上传任务不存在");
        }

        if (task.getFileId() == null || task.getFileId().trim().isEmpty()) {
            task.setFileId(UUID.randomUUID().toString().replace("-", ""));
            uploadTaskRepository.save(task, uploadTaskRepository.isFinished(task.getUploader(), task.getFileIdentifier()));
        }

        AssetId assetId = new AssetId(task.getFileId());
        Asset asset = assetRepository.find(assetId);
        if (asset == null) {
            asset = new Asset(assetId);
        }
        String now = String.valueOf(new Date().getTime());
        asset.updateStorage(task.getBucketName(), task.getObjectKey());
        asset.updateFileMetadata(task.getFileIdentifier(), task.getFileName(), suffixOf(task.getFileName()), task.getTotalSize(), now);
        if (asset.getCreatedUser() == null || asset.getCreatedUser().trim().isEmpty()) {
            asset.setCreated(userId, now);
        }

        if (asset.getStatus() == AssetStatus.UPLOADING) {
            asset.completeUpload();
        }
        if (isUpload) {
            if (asset.getOwnerCount() == null || asset.getOwnerCount() == 0) {
                asset.acquireReference();
            }
        } else {
            asset.acquireReference();
        }
        assetRepository.save(asset);
        return task.getFileId();
    }

    @Override
    public void delete(String fileId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            throw new ValidationException("文件不存在！");
        }
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("文件不存在！");
        }
        try {
            asset.releaseReference();
        } catch (Exception e) {
            throw new ValidationException(e.getMessage());
        }
        assetRepository.save(asset);
        uploadTaskRepository.deleteAllByFileId(fileId);
    }

    @Override
    public DownloadContent download(String fileId) {
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("未找到该文件！");
        }
        asset.increaseDownloadCount();
        assetRepository.save(asset);

        InputStream in = objectStorage.openStream(asset.getBucketName(), asset.getObjectKey());
        if (in == null) {
            throw new NotFoundException("文件内容不存在");
        }
        return new DownloadContent(asset.getFileName(), in);
    }

    @Override
    public JSONObject getFileInfo(String fileId) {
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("未找到此文件！");
        }
        HashMap<String, Object> fileInfoMap = new HashMap<>();
        fileInfoMap.put("id", asset.getId().getValue());
        fileInfoMap.put("name", asset.getFileName());
        fileInfoMap.put("type", asset.getFileSuffix());
        fileInfoMap.put("size", asset.getSize());
        fileInfoMap.put("previewCount", asset.getPreviewCount());
        fileInfoMap.put("downloadCount", asset.getDownloadCount());
        fileInfoMap.put("publishCount", asset.getPublishCount());
        fileInfoMap.put("ownerCount", asset.getOwnerCount());
        fileInfoMap.put("isEnablePublish", asset.getEnablePublish());
        fileInfoMap.put("isPublic", asset.getIsPublic());
        fileInfoMap.put("createdTime", asset.getCreatedTime());
        fileInfoMap.put("updatedTime", asset.getUpdatedTime());
        fileInfoMap.put("status", asset.getStatus().name());
        return new JSONObject(fileInfoMap);
    }

    @Override
    public String getFilePreviewUrl(String fileId) {
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("未找到该文件！");
        }
        asset.increasePreviewCount();
        assetRepository.save(asset);
        return objectStorage.getPreviewUrl(asset.getBucketName(), asset.getObjectKey());
    }

    @Override
    public String shareFile(String fromUser, List<String> toUsers, String fileId) {
        return "消息发送成功！";
    }

    @Override
    public String importResource(String userId, String fileId, String catalogId) {
        if (userId == null || fileId == null) {
            throw new ValidationException("参数不合法");
        }
        Asset source = assetRepository.find(new AssetId(fileId));
        if (source == null) {
            throw new NotFoundException("源文件不存在");
        }
        String newAssetIdValue = UUID.randomUUID().toString().replace("-", "");
        Asset asset = new Asset(new AssetId(newAssetIdValue));
        String now = String.valueOf(new Date().getTime());
        asset.updateStorage(source.getBucketName(), source.getObjectKey());
        asset.updateFileMetadata(source.getMd5(), source.getFileName(), source.getFileSuffix(), source.getSize(), now);
        asset.setCreated(userId, now);
        if (asset.getStatus() == AssetStatus.UPLOADING) {
            asset.completeUpload();
        }
        asset.acquireReference();
        assetRepository.save(asset);
        return newAssetIdValue;
    }

    @Override
    public String unzip(String userId, String fileId, String catalogId) {
        if (fileId == null || userId == null) {
            throw new ValidationException("参数不合法");
        }
        Asset zipAsset = assetRepository.find(new AssetId(fileId));
        if (zipAsset == null) {
            throw new NotFoundException("文件不存在！");
        }
        if (!"zip".equalsIgnoreCase(zipAsset.getFileSuffix())) {
            throw new ValidationException("文件类型不支持解压！");
        }

        int successCount = 0;
        try (InputStream original = objectStorage.openStream(zipAsset.getBucketName(), zipAsset.getObjectKey())) {
            if (original == null) {
                throw new NotFoundException("文件内容不存在");
            }
            try (ZipInputStream zis = new ZipInputStream(original)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String fileName = entry.getName();
                    if (fileName == null || fileName.trim().isEmpty()) {
                        continue;
                    }
                    String safeName = safeName(fileName);
                    String objectKey = userId + "/" + UUID.randomUUID() + "_" + safeName;
                    objectStorage.putObject(zipAsset.getBucketName(), objectKey, zis);

                    String newAssetIdValue = UUID.randomUUID().toString().replace("-", "");
                    Asset asset = new Asset(new AssetId(newAssetIdValue));
                    String now = String.valueOf(new Date().getTime());
                    asset.updateStorage(zipAsset.getBucketName(), objectKey);
                    asset.updateFileMetadata(null, safeName, suffixOf(safeName), entry.getSize(), now);
                    asset.setCreated(userId, now);
                    if (asset.getStatus() == AssetStatus.UPLOADING) {
                        asset.completeUpload();
                    }
                    asset.acquireReference();
                    assetRepository.save(asset);
                    successCount++;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("解压失败！", e);
        }
        return "解压完成，成功解压文件数：" + successCount;
    }

    @Override
    public boolean checkPublicationConstraint(String assetId) {
        Asset asset = assetRepository.find(new AssetId(assetId));
        if (asset == null) {
            throw new NotFoundException("Asset not found");
        }
        Boolean enablePublish = asset.getEnablePublish();
        return enablePublish == null || Boolean.TRUE.equals(enablePublish);
    }

    @Override
    public String getViolationReason(String assetId) {
        Asset asset = assetRepository.find(new AssetId(assetId));
        if (asset == null) {
            throw new NotFoundException("Asset not found");
        }
        if (Boolean.FALSE.equals(asset.getEnablePublish())) {
            return "Asset publication is disabled by owner or administrator.";
        }
        return null;
    }

    @Override
    public void updatePublicationStatus(String assetId, boolean isPublic) {
        Asset asset = assetRepository.find(new AssetId(assetId));
        if (asset == null) {
            throw new NotFoundException("Asset not found");
        }
        asset.updatePublicStatus(isPublic);
        assetRepository.save(asset);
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

    private String safeName(String name) {
        String n = name.replace("\\", "/");
        int idx = n.lastIndexOf('/');
        if (idx >= 0) {
            n = n.substring(idx + 1);
        }
        return n.trim().isEmpty() ? "file" : n;
    }
}
