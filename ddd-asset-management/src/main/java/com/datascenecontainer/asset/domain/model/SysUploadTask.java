package com.datascenecontainer.asset.domain.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class SysUploadTask implements Serializable {
    private String id;
    private String uploadId;
    private String fileId;
    private String fileIdentifier;
    private String fileName;
    private String bucketName;
    private String objectKey;
    private Long totalSize;
    private Long chunkSize;
    private Integer chunkNum;
    private String uploader;
}
