package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(description = "已上传分片信息")
public class UploadedPartDTO {
    @Schema(description = "分片编号")
    private Integer partNumber;

    @Schema(description = "ETag")
    private String eTag;

    @Schema(description = "分片大小")
    private Long size;
}
