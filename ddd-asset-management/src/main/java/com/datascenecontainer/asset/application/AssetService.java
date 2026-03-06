package com.datascenecontainer.asset.application;

import com.alibaba.fastjson.JSONObject;
import java.util.List;

public interface AssetService {
    String completeUpload(String userId, String taskId, String catalogId, boolean isPublic, boolean isUpload);

    void delete(String fileId);

    DownloadContent download(String fileId);

    JSONObject getFileInfo(String fileId);

    String getFilePreviewUrl(String fileId);

    String shareFile(String fromUser, List<String> toUsers, String fileId);

    String importResource(String userId, String fileId, String catalogId);

    String unzip(String userId, String fileId, String catalogId);

    // Publication Governance
    boolean checkPublicationConstraint(String assetId);

    String getViolationReason(String assetId);

    void updatePublicationStatus(String assetId, boolean isPublic);
}
