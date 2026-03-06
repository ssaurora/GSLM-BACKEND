package com.datascenecontainer.publication.domain.publication.port;

public interface AssetAclService {
    /**
     * Check if the asset allows publication.
     * @param assetId The asset ID
     * @return true if allowed, false otherwise (or throws exception)
     */
    boolean canPublish(String assetId);
    
    /**
     * Get the violation reason if not allowed.
     */
    String getViolationReason(String assetId);

    /**
     * Update the public status of the asset.
     */
    void updatePublicStatus(String assetId, boolean isPublic);
}
