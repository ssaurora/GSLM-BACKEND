package com.datascenecontainer.asset.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "文件上传任务信息DTO")
public class TaskInfoDTO {

    @Schema(description = "文件分片上传是否完成")
    private boolean finished;

    @Schema(description = "文件存储地址")
    private String path;

    @Schema(description = "任务记录")
    private TaskRecordDTO taskRecord;
}
