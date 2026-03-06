package com.datascenecontainer.asset.interfaces;

import com.alibaba.fastjson.JSONObject;
import com.datascenecontainer.asset.interfaces.dto.DeleteFileDTO;
import com.datascenecontainer.asset.interfaces.dto.FileShareDTO;
import com.datascenecontainer.asset.interfaces.dto.FileShareImportDTO;
import com.datascenecontainer.asset.interfaces.dto.InitTaskParam;
import com.datascenecontainer.asset.interfaces.dto.TaskInfoDTO;
import com.datascenecontainer.asset.interfaces.dto.UnzipFileDTO;

public interface AssetRpcService {
    ApiResponse<TaskInfoDTO> initUploadTask(InitTaskParam param);

    ApiResponse<String> preSignUploadUrl(String userId, String identifier, Integer partNumber);

    ApiResponse<String> completeFileUpload(String userId, String identifier, String catalogId, boolean isPublic);

    ApiResponse<String> delete(DeleteFileDTO deleteFileDTO);

    ApiResponse<JSONObject> getFileInfo(String fileId);

    ApiResponse<String> getFilePreviewUrl(String fileId);

    ApiResponse<String> shareFile(FileShareDTO fileShareDTO);

    ApiResponse<String> unzip(UnzipFileDTO unzipFileDTO);

    ApiResponse<String> importResource(FileShareImportDTO fileShareImportDTO);

    // Publication Governance
    
    /**
     * Check if the asset allows publication.
     */
    ApiResponse<Boolean> checkPublicationConstraint(String assetId);

    /**
     * Get the violation reason if not allowed.
     */
    ApiResponse<String> getViolationReason(String assetId);

    /**
     * Update the public status of the asset (Callback from Publication Domain).
     */
    ApiResponse<Boolean> updatePublicationStatus(String assetId, boolean isPublic);
}

