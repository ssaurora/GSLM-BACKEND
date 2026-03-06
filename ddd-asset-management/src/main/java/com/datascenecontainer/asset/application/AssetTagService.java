package com.datascenecontainer.asset.application;

import com.datascenecontainer.asset.domain.model.Asset;

import java.util.List;

public interface AssetTagService {
    Asset getFileTag(String fileId);

    void updateFileTag(String userId, String fileId, String type, List<String> location, List<String> attr, List<String> other);

    void deleteFileTag(String fileId);

    List<Asset> getAllFileTag(String userId);
}
