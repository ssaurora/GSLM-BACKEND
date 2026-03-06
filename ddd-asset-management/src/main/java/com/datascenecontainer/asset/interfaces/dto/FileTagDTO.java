package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(description = "文件标签DTO")
public class FileTagDTO {
    @Schema(description = "文件ID")
    private String fileId;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "位置")
    private List<String> location;

    @Schema(description = "属性")
    private List<String> attr;

    @Schema(description = "其他")
    private List<String> other;
}
