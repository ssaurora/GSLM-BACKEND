package com.datascenecontainer.asset.interfaces;

import com.alibaba.fastjson.JSONObject;
import com.datascenecontainer.asset.interfaces.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.BindingResult;
import jakarta.servlet.http.HttpServletResponse;

@Tag(name = "AssetService", description = "文件管理接口")
public interface AssetApi {

    @Operation(summary = "创建一个文件上传任务")
    ApiResponse<TaskInfoDTO> initUploadTask(
            @Parameter(description = "初始化任务参数", required = true) InitTaskParam param,
            @Parameter(hidden = true) BindingResult bindingResult
    );

    @Operation(summary = "获取文件上传分片预签名上传地址")
    ApiResponse<String> preSignUploadUrl(
            @Parameter(description = "用户ID", required = true) String userId,
            @Parameter(description = "文件标识", required = true) String identifier,
            @Parameter(description = "分片序号", required = true) Integer partNumber
    );

    @Operation(summary = "完成文件上传(合并分片并创建文件引用)")
    ApiResponse<String> completeFileUpload(
            @Parameter(description = "用户ID", required = true) String userId,
            @Parameter(description = "文件标识", required = true) String identifier,
            @Parameter(description = "目录ID") String catalogId,
            @Parameter(description = "是否公开") boolean isPublic
    );

    @Operation(summary = "文件删除")
    ApiResponse<String> delete(
            @Parameter(description = "删除文件参数", required = true) DeleteFileDTO deleteFileDTO
    );

    @Operation(summary = "文件下载")
    void download(
            @Parameter(description = "文件ID", required = true) String fileId,
            @Parameter(hidden = true) HttpServletResponse response
    );

    @Operation(summary = "获取文件详细信息")
    ApiResponse<JSONObject> getFileInfo(
            @Parameter(description = "文件ID", required = true) String fileId
    );

    @Operation(summary = "获取文件预览url")
    ApiResponse<String> getFilePreviewUrl(
            @Parameter(description = "文件ID", required = true) String fileId
    );

    @Operation(summary = "文件分享")
    ApiResponse<String> shareFile(
            @Parameter(description = "文件分享参数", required = true) FileShareDTO fileShareDTO
    );

    @Operation(summary = "zip解压")
    ApiResponse<String> unzip(
            @Parameter(description = "解压参数", required = true) UnzipFileDTO unzipFileDTO
    );

    @Operation(summary = "文件导入")
    ApiResponse<String> importResource(
            @Parameter(description = "导入参数", required = true) FileShareImportDTO fileShareImportDTO
    );
}
