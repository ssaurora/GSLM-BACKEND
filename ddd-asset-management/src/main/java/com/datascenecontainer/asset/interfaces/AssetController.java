package com.datascenecontainer.asset.interfaces;

import com.alibaba.fastjson.JSONObject;
import com.datascenecontainer.asset.application.DownloadContent;
import com.datascenecontainer.asset.application.AssetUploadService;
import com.datascenecontainer.asset.application.AssetService;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/file")
public class AssetController implements AssetApi {

    private final AssetService assetService;
    private final AssetUploadService assetUploadService;
    private static final Logger logger = LoggerFactory.getLogger(AssetController.class);

    public AssetController(AssetService assetService, AssetUploadService assetUploadService) {
        this.assetService = assetService;
        this.assetUploadService = assetUploadService;
    }

    @Override
    @PostMapping("/upload/init")
    public ApiResponse<TaskInfoDTO> initUploadTask(@Valid @RequestBody InitTaskParam param, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ApiResponse.fail(bindingResult.getFieldError().getDefaultMessage());
        }
        try {
            UploadTaskInfo info = assetUploadService.initTask(
                    param.getUserId(),
                    param.getIdentifier(),
                    param.getTotalSize(),
                    param.getChunkSize(),
                    param.getFileName(),
                    param.getObjectName(),
                    param.getFileId()
            );
            return ApiResponse.ok(toDto(info));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    // 移除 taskInfo 接口，因为 initTask 已经返回了相同的信息

    @Override
    @GetMapping("/upload/presign/{userId}/{identifier}/{partNumber}")
    public ApiResponse<String> preSignUploadUrl(@PathVariable("userId") String userId,
                                                @PathVariable("identifier") String identifier,
                                                @PathVariable("partNumber") Integer partNumber) {
        try {
            UploadTaskInfo info = assetUploadService.getTaskInfo(userId, identifier);
            SysUploadTask task = info == null ? null : info.getTask();
            if (task == null) {
                return ApiResponse.fail("分片任务不存在");
            }
            Map<String, String> params = new HashMap<>();
            params.put("partNumber", partNumber.toString());
            params.put("uploadId", task.getUploadId());
            return ApiResponse.ok(assetUploadService.genPreSignUploadUrl(task.getBucketName(), task.getObjectKey(), params));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @PostMapping("/upload/complete/{userId}/{identifier}")
    public ApiResponse<String> completeFileUpload(@PathVariable("userId") String userId,
                                                   @PathVariable("identifier") String identifier,
                                                   @RequestParam(value = "catalogId", required = false) String catalogId,
                                                   @RequestParam(value = "isPublic", required = false, defaultValue = "false") boolean isPublic) {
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
    @DeleteMapping
    public ApiResponse<String> delete(@RequestBody DeleteFileDTO deleteFileDTO) {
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
    @GetMapping("/download/{fileId}")
    public void download(@PathVariable("fileId") String fileId, HttpServletResponse response) {
        try {
            DownloadContent content = assetService.download(fileId);
            response.setContentType("application/octet-stream");
            try (InputStream in = content.getStream(); OutputStream out = response.getOutputStream()) {
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) >= 0) {
                    out.write(buf, 0, len);
                }
                response.flushBuffer();
            }
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            writeJsonError(response, 404, e.getMessage());
        } catch (Exception e) {
            writeJsonError(response, 500, "Internal system error: " + e.getMessage());
        }
    }

    @Override
    @GetMapping("/getFileInfo/{fileId}")
    public ApiResponse<JSONObject> getFileInfo(@PathVariable("fileId") String fileId) {
        try {
            return ApiResponse.ok(assetService.getFileInfo(fileId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @GetMapping("/getFilePreviewUrl/{fileId}")
    public ApiResponse<String> getFilePreviewUrl(@PathVariable("fileId") String fileId) {
        try {
            return ApiResponse.ok(assetService.getFilePreviewUrl(fileId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @PostMapping("/share")
    public ApiResponse<String> shareFile(@RequestBody FileShareDTO fileShareDTO) {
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
    @PostMapping("/unzip")
    public ApiResponse<String> unzip(@RequestBody UnzipFileDTO unzipFileDTO) {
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
    @PostMapping("/import")
    public ApiResponse<String> importResource(@RequestBody FileShareImportDTO fileShareImportDTO) {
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

    private void writeJsonError(HttpServletResponse response, long code, String message) {
        response.setContentType("application/json");
        try {
            HashMap<String, Object> body = new HashMap<>();
            body.put("code", code);
            body.put("message", message);
            response.getWriter().print(new JSONObject(body).toJSONString());
        } catch (Exception e) {
            throw new RuntimeException(e);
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
