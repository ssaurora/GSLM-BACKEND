package com.datascenecontainer.asset.interfaces;

public interface AssetRpcService {
    ApiResponse<Boolean> checkPublicationConstraint(String assetId);
    ApiResponse<String> getViolationReason(String assetId);
    ApiResponse<Boolean> updatePublicationStatus(String assetId, boolean isPublic);
}
