package com.datascenecontainer.asset.domain.event;

import com.datascenecontainer.asset.domain.vo.AssetId;

import java.io.Serializable;

public class AssetUploadedEvent implements Serializable {
    private final AssetId assetId;

    public AssetUploadedEvent(AssetId assetId) {
        this.assetId = assetId;
    }

    public AssetId getAssetId() {
        return assetId;
    }
}
