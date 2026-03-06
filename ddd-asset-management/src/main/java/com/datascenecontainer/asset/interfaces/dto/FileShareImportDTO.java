package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(description = "文件导入DTO")
public class FileShareImportDTO {
    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "文件ID")
    private String fileId;

    @Schema(description = "目录ID")
    private String catalogId;
}
