package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@ToString
@Accessors(chain = true)
@Schema(description = "初始化文件上传请求参数")
public class InitTaskParam {

    @Schema(description = "文件MD5")
    @NotBlank(message = "文件标识不能为空")
    private String identifier;

    @Schema(description = "文件大小")
    @NotNull(message = "文件大小不能为空")
    private Long totalSize;

    @Schema(description = "文件分片大小")
    @NotNull(message = "分片大小不能为空")
    private Long chunkSize;

    @Schema(description = "文件名称")
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    @Schema(description = "对象Id")
    private String objectName;

    @Schema(description = "上传用户")
    @NotBlank(message = "上传用户不能为空")
    private String userId;

    @Schema(description = "文件Id")
    private String fileId;
}
