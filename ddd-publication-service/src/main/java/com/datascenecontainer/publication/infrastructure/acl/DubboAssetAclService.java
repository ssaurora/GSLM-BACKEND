package com.datascenecontainer.publication.infrastructure.acl;

import com.datascenecontainer.asset.interfaces.ApiResponse;
import com.datascenecontainer.asset.interfaces.AssetRpcService;
import com.datascenecontainer.publication.domain.publication.port.AssetAclService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

@Service
public class DubboAssetAclService implements AssetAclService {

    @DubboReference(version = "1.0.0", check = false)
    private AssetRpcService assetRpcService;

    @Override
    public boolean canPublish(String assetId) {
        if (assetRpcService == null) {
            return false;
        }
        try {
            ApiResponse<Boolean> response = assetRpcService.checkPublicationConstraint(assetId);
            return response != null && response.success && Boolean.TRUE.equals(response.data);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getViolationReason(String assetId) {
        if (assetRpcService == null) {
            return "Asset RPC unavailable";
        }
        try {
            ApiResponse<String> response = assetRpcService.getViolationReason(assetId);
            if (response != null && response.success) {
                return response.data;
            }
            return "Unknown reason (RPC failure)";
        } catch (Exception e) {
            return "Asset RPC unavailable";
        }
    }

    @Override
    public void updatePublicStatus(String assetId, boolean isPublic) {
        if (assetRpcService == null) {
            throw new IllegalStateException("Asset RPC unavailable");
        }
        try {
            ApiResponse<Boolean> response = assetRpcService.updatePublicationStatus(assetId, isPublic);
            if (response == null || !response.success || !Boolean.TRUE.equals(response.data)) {
                String message = response == null ? "Asset RPC failure" : response.message;
                throw new IllegalStateException("Failed to update asset public status: " + message);
            }
        } catch (Exception e) {
            if (e instanceof IllegalStateException) {
                throw e;
            }
            throw new IllegalStateException("Failed to update asset public status via RPC", e);
        }
    }
}
