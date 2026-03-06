package com.datascenecontainer.asset.interfaces;

import com.alibaba.fastjson.JSONObject;
import com.datascenecontainer.asset.application.AssetService;
import com.datascenecontainer.asset.application.AssetUploadService;
import com.datascenecontainer.asset.application.UploadTaskInfo;
import com.datascenecontainer.asset.domain.common.ForbiddenException;
import com.datascenecontainer.asset.domain.common.NotFoundException;
import com.datascenecontainer.asset.domain.common.ValidationException;
import com.datascenecontainer.asset.domain.model.SysUploadTask;
import com.datascenecontainer.asset.interfaces.dto.DeleteFileDTO;
import com.datascenecontainer.asset.interfaces.dto.FileShareDTO;
import com.datascenecontainer.asset.interfaces.dto.FileShareImportDTO;
import com.datascenecontainer.asset.interfaces.dto.InitTaskParam;
import com.datascenecontainer.asset.interfaces.dto.TaskInfoDTO;
import com.datascenecontainer.asset.interfaces.dto.TaskRecordDTO;
import com.datascenecontainer.asset.interfaces.dto.UnzipFileDTO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@DubboService(version = "1.0.0")
@Component
public class AssetRpcDubboServiceImpl implements AssetRpcService {

    private final AssetService assetService;
    private final AssetUploadService assetUploadService;

    public AssetRpcDubboServiceImpl(AssetService assetService, AssetUploadService assetUploadService) {
        this.assetService = assetService;
        this.assetUploadService = assetUploadService;
    }

    @Override
    public ApiResponse<TaskInfoDTO> initUploadTask(InitTaskParam param) {
        try {
            UploadTaskInfo info = assetUploadService.initTask(
                    param == null ? null : param.getUserId(),
                    param == null ? null : param.getIdentifier(),
                    param == null ? null : param.getTotalSize(),
                    param == null ? null : param.getChunkSize(),
                    param == null ? null : param.getFileName(),
                    param == null ? null : param.getObjectName(),
                    param == null ? null : param.getFileId()
            );
            return ApiResponse.ok(toDto(info));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> preSignUploadUrl(String userId, String identifier, Integer partNumber) {
        try {
            UploadTaskInfo info = assetUploadService.getTaskInfo(userId, identifier);
            SysUploadTask task = info == null ? null : info.getTask();
            if (task == null) {
                return ApiResponse.fail("分片任务不存在");
            }
            Map<String, String> params = new HashMap<>();
            params.put("partNumber", String.valueOf(partNumber));
            params.put("uploadId", task.getUploadId());
            return ApiResponse.ok(assetUploadService.genPreSignUploadUrl(task.getBucketName(), task.getObjectKey(), params));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> completeFileUpload(String userId, String identifier, String catalogId, boolean isPublic) {
        try {
            assetUploadService.merge(userId, identifier);
            UploadTaskInfo info = assetUploadService.getTaskInfo(userId, identifier);
            SysUploadTask task = info == null ? null : info.getTask();
            if (task == null || task.getId() == null || task.getId().trim().isEmpty()) {
                return ApiResponse.fail("上传任务不存在");
            }
            String fileId = assetService.completeUpload(userId, task.getId(), catalogId, isPublic, true);
            return ApiResponse.ok(fileId);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> delete(DeleteFileDTO deleteFileDTO) {
        try {
            assetService.delete(deleteFileDTO == null ? null : deleteFileDTO.getFileId());
            return ApiResponse.ok("删除成功!");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<JSONObject> getFileInfo(String fileId) {
        try {
            return ApiResponse.ok(assetService.getFileInfo(fileId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> getFilePreviewUrl(String fileId) {
        try {
            return ApiResponse.ok(assetService.getFilePreviewUrl(fileId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> shareFile(FileShareDTO fileShareDTO) {
        try {
            return ApiResponse.ok(assetService.shareFile(
                    fileShareDTO == null ? null : fileShareDTO.getFromUser(),
                    fileShareDTO == null ? null : fileShareDTO.getToUsers(),
                    fileShareDTO == null ? null : fileShareDTO.getFileId()
            ));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> unzip(UnzipFileDTO unzipFileDTO) {
        try {
            return ApiResponse.ok(assetService.unzip(
                    unzipFileDTO == null ? null : unzipFileDTO.getUserId(),
                    unzipFileDTO == null ? null : unzipFileDTO.getFileId(),
                    unzipFileDTO == null ? null : unzipFileDTO.getCatalogId()
            ));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> importResource(FileShareImportDTO fileShareImportDTO) {
        try {
            return ApiResponse.ok(assetService.importResource(
                    fileShareImportDTO == null ? null : fileShareImportDTO.getUserId(),
                    fileShareImportDTO == null ? null : fileShareImportDTO.getFileId(),
                    fileShareImportDTO == null ? null : fileShareImportDTO.getCatalogId()
            ));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<Boolean> checkPublicationConstraint(String assetId) {
        try {
            return ApiResponse.ok(assetService.checkPublicationConstraint(assetId));
        } catch (NotFoundException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> getViolationReason(String assetId) {
        try {
            return ApiResponse.ok(assetService.getViolationReason(assetId));
        } catch (NotFoundException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<Boolean> updatePublicationStatus(String assetId, boolean isPublic) {
        try {
            assetService.updatePublicationStatus(assetId, isPublic);
            return ApiResponse.ok(true);
        } catch (NotFoundException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    private TaskInfoDTO toDto(UploadTaskInfo info) {
        if (info == null) {
            return new TaskInfoDTO().setFinished(false).setPath(null).setTaskRecord(null);
        }
        return new TaskInfoDTO()
                .setFinished(info.isFinished())
                .setPath(info.getPath())
                .setTaskRecord(TaskRecordDTO.convertFromEntity(info.getTask()));
    }
}

