package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(description = "文件上传(完成)DTO")
public class UploadFileDTO {
    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "上传任务ID")
    private String taskId;

    @Schema(description = "目录ID")
    private String catalogId;
}
