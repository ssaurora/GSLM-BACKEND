package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(description = "文件分享DTO")
public class FileShareDTO {
    @Schema(description = "分享者邮箱")
    private String fromUser;

    @Schema(description = "接收者邮箱列表")
    private List<String> toUsers;

    @Schema(description = "文件ID")
    private String fileId;
}
