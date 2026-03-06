package com.datascenecontainer.asset.domain.model;

import com.datascenecontainer.asset.domain.common.ForbiddenException;
import com.datascenecontainer.asset.domain.common.ValidationException;
import com.datascenecontainer.asset.domain.vo.AssetId;
import com.datascenecontainer.asset.domain.vo.Tag;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Asset {
    private AssetId id;
    private AssetStatus status;
    private Set<Tag> tags;

    private String md5;
    private String fileName;
    private String fileSuffix;
    private Long size;
    private Long previewCount;
    private Long downloadCount;
    private Long publishCount;
    private Long ownerCount;
    private Boolean isEnablePublish;
    private Boolean isPublic;
    private Integer perms;
    private String bucketName;
    private String objectKey;
    private String createdUser;
    private String createdTime;
    private String updatedTime;

    public Asset(AssetId id) {
        if (id == null) {
            throw new ValidationException("AssetId不能为空");
        }
        this.id = id;
        this.status = AssetStatus.UPLOADING;
        this.tags = new HashSet<>();
        this.previewCount = 0L;
        this.downloadCount = 0L;
        this.publishCount = 0L;
        this.ownerCount = 0L;
        this.isEnablePublish = true;
    }

    public AssetId getId() {
        return id;
    }

    public AssetStatus getStatus() {
        return status;
    }

    public Set<Tag> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    public String getMd5() {
        return md5;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFileSuffix() {
        return fileSuffix;
    }

    public Long getSize() {
        return size;
    }

    public Long getPreviewCount() {
        return previewCount;
    }

    public Long getDownloadCount() {
        return downloadCount;
    }

    public Long getPublishCount() {
        return publishCount;
    }

    public Long getOwnerCount() {
        return ownerCount;
    }

    public Boolean getEnablePublish() {
        return isEnablePublish;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public Integer getPerms() {
        return perms;
    }

    public String getBucketName() {
        return bucketName;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public String getCreatedUser() {
        return createdUser;
    }

    public String getCreatedTime() {
        return createdTime;
    }

    public String getUpdatedTime() {
        return updatedTime;
    }

    public void completeUpload() {
        if (status != AssetStatus.UPLOADING) {
            throw new ForbiddenException("非法状态变更");
        }
        this.status = AssetStatus.READY;
    }

    public void markDeleted() {
        if (status == AssetStatus.DELETED) return;
        this.status = AssetStatus.DELETED;
    }

    public void acquireReference() {
        if (status == AssetStatus.DELETED) {
            throw new ForbiddenException("资源已删除");
        }
        this.ownerCount = Math.max(0L, ownerCount) + 1;
    }

    public void releaseReference() {
        if (ownerCount == null || ownerCount <= 0) {
            throw new ValidationException("非法引用计数");
        }
        this.ownerCount = ownerCount - 1;
        if (this.ownerCount == 0) {
            this.previewCount = 0L;
            this.downloadCount = 0L;
            this.markDeleted();
        }
    }

    public void increasePreviewCount() {
        this.previewCount = Math.max(0L, previewCount) + 1;
    }

    public void increaseDownloadCount() {
        this.downloadCount = Math.max(0L, downloadCount) + 1;
    }

    public void updatePublicStatus(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public void replaceTags(Set<Tag> tags) {
        if (tags == null) {
            this.tags = new HashSet<>();
        } else {
            this.tags = new HashSet<>(tags);
        }
    }

    public void clearTags() {
        this.tags = new HashSet<>();
    }

    public void hydrateFromPersistence(AssetStatus status,
                                       Set<Tag> tags,
                                       String md5,
                                       String fileName,
                                       String fileSuffix,
                                       Long size,
                                       Long previewCount,
                                       Long downloadCount,
                                       Long publishCount,
                                       Long ownerCount,
                                       Boolean isEnablePublish,
                                       Boolean isPublic,
                                       Integer perms,
                                       String bucketName,
                                       String objectKey,
                                       String createdUser,
                                       String createdTime,
                                       String updatedTime) {
        this.status = status == null ? AssetStatus.READY : status;
        this.tags = tags == null ? new HashSet<>() : new HashSet<>(tags);
        this.md5 = md5;
        this.fileName = fileName;
        this.fileSuffix = fileSuffix;
        this.size = size;
        this.previewCount = previewCount == null ? 0L : previewCount;
        this.downloadCount = downloadCount == null ? 0L : downloadCount;
        this.publishCount = publishCount == null ? 0L : publishCount;
        this.ownerCount = ownerCount == null ? 0L : ownerCount;
        this.isEnablePublish = isEnablePublish;
        this.isPublic = isPublic != null && isPublic;
        this.perms = perms;
        this.bucketName = bucketName;
        this.objectKey = objectKey;
        this.createdUser = createdUser;
        this.createdTime = createdTime;
        this.updatedTime = updatedTime;
    }

    public void updateFileMetadata(String md5, String fileName, String fileSuffix, Long size, String updatedTime) {
        this.md5 = md5;
        this.fileName = fileName;
        this.fileSuffix = fileSuffix;
        this.size = size;
        this.updatedTime = updatedTime;
    }

    public void updateStorage(String bucketName, String objectKey) {
        this.bucketName = bucketName;
        this.objectKey = objectKey;
    }

    public void setCreated(String createdUser, String createdTime) {
        this.createdUser = createdUser;
        this.createdTime = createdTime;
    }
}
