package com.datascenecontainer.asset.domain.port;

import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.vo.AssetId;

import java.util.List;

public interface AssetRepository {
    Asset find(AssetId id);

    void save(Asset asset);

    List<Asset> findByCreatedUser(String createdUser);
}
