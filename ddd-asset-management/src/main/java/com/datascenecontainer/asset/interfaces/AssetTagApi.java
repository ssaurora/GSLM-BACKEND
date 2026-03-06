package com.datascenecontainer.asset.interfaces;

import com.datascenecontainer.asset.interfaces.dto.FileTagDTO;
import com.datascenecontainer.asset.interfaces.dto.UpdateFileTagDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Tag(name = "AssetTagService", description = "文件标签接口")
public interface AssetTagApi {

    @Operation(summary = "获取某个文件标签")
    ApiResponse<FileTagDTO> getFileTag(@Parameter(description = "文件ID") String fileId);

    @Operation(summary = "更新文件标签")
    ApiResponse<String> updateFileTag(
            @Parameter(description = "用户ID") String userId,
            @Parameter(description = "文件ID") String fileId,
            @Parameter(description = "更新标签参数") UpdateFileTagDTO updateFileTagDTO
    );

    @Operation(summary = "删除文件标签")
    ApiResponse<String> deleteFileTag(@Parameter(description = "文件ID") String fileId);

    @Operation(summary = "获取所有文件标签")
    ApiResponse<List<FileTagDTO>> getAllFileTag(@Parameter(description = "用户ID") String userId);
}
