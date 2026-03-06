package com.datascenecontainer.asset.testdoubles;

import com.datascenecontainer.asset.domain.port.ObjectStorage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryObjectStorage implements ObjectStorage {
    private final Map<String, byte[]> objects = new ConcurrentHashMap<>();

    private String key(String bucketName, String objectKey) {
        return bucketName + "/" + objectKey;
    }

    @Override
    public String getPath(String bucketName, String objectKey) {
        return "mem://" + bucketName + "/" + objectKey;
    }

    @Override
    public String getPreviewUrl(String bucketName, String objectKey) {
        return "mem://preview/" + bucketName + "/" + objectKey;
    }

    @Override
    public String createMultipartUpload(String bucketName, String objectKey) {
        return UUID.randomUUID().toString();
    }

    @Override
    public void completeMultipartUpload(String bucketName, String objectKey, String uploadId) {
        // No-op for in-memory storage
    }

    @Override
    public String genPreSignUploadUrl(String bucketName, String objectKey, Map<String, String> params) {
        return "mem://presign/" + bucketName + "/" + objectKey;
    }

    @Override
    public InputStream openStream(String bucketName, String objectKey) {
        byte[] data = objects.get(key(bucketName, objectKey));
        if (data == null) {
            return null;
        }
        return new ByteArrayInputStream(data);
    }

    @Override
    public void putObject(String bucketName, String objectKey, InputStream inputStream) {
        if (bucketName == null || objectKey == null || inputStream == null) {
            return;
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = inputStream.read(buf)) >= 0) {
                out.write(buf, 0, len);
            }
            objects.put(key(bucketName, objectKey), out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
