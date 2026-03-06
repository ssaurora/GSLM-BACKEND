package com.datascenecontainer.asset.interfaces.dto;

import com.datascenecontainer.asset.domain.model.SysUploadTask;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Collections;
import java.util.List;

@Data
@ToString
@Accessors(chain = true)
@Schema(description = "文件上传任务记录DTO")
public class TaskRecordDTO {

    @Schema(description = "文件上传任务ID")
    private String id;

    @Schema(description = "文件上传ID")
    private String uploadId;

    @Schema(description = "文件ID")
    private String fileId;

    @Schema(description = "文件MD5")
    private String fileIdentifier;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "所属桶")
    private String bucketName;

    @Schema(description = "对象Key")
    private String objectKey;

    @Schema(description = "文件总大小")
    private Long totalSize;

    @Schema(description = "文件块大小")
    private Long chunkSize;

    @Schema(description = "文件块数")
    private Integer chunkNum;

    @Schema(description = "上传用户")
    private String uploader;

    @Schema(description = "已上传的文件分片")
    private List<UploadedPartDTO> exitPartList;

    public static TaskRecordDTO convertFromEntity(SysUploadTask task) {
        if (task == null) {
            return null;
        }
        TaskRecordDTO dto = new TaskRecordDTO();
        dto.setId(task.getId());
        dto.setUploadId(task.getUploadId());
        dto.setFileId(task.getFileId());
        dto.setFileIdentifier(task.getFileIdentifier());
        dto.setFileName(task.getFileName());
        dto.setBucketName(task.getBucketName());
        dto.setObjectKey(task.getObjectKey());
        dto.setTotalSize(task.getTotalSize());
        dto.setChunkSize(task.getChunkSize());
        dto.setChunkNum(task.getChunkNum());
        dto.setUploader(task.getUploader());
        dto.setExitPartList(Collections.emptyList());
        return dto;
    }
}
