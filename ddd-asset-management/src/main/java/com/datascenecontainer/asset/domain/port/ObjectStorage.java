package com.datascenecontainer.asset.domain.port;

import java.io.InputStream;
import java.util.Map;

public interface ObjectStorage {
    String getPath(String bucketName, String objectKey);

    String getPreviewUrl(String bucketName, String objectKey);

    String createMultipartUpload(String bucketName, String objectKey);

    void completeMultipartUpload(String bucketName, String objectKey, String uploadId);

    String genPreSignUploadUrl(String bucketName, String objectKey, Map<String, String> params);

    InputStream openStream(String bucketName, String objectKey);

    void putObject(String bucketName, String objectKey, InputStream inputStream);
}
