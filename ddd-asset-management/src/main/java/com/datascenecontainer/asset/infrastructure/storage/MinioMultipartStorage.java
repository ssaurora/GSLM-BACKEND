package com.datascenecontainer.asset.infrastructure.storage;

import com.datascenecontainer.asset.domain.port.ObjectStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class MinioMultipartStorage implements ObjectStorage {
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final String endpoint;

    public MinioMultipartStorage(
            @Value("${minio.endpoint}") String endpoint,
            @Value("${minio.accessKey}") String accessKey,
            @Value("${minio.secretKey}") String secretKey
    ) {
        this.endpoint = endpoint;
        // Ensure endpoint has protocol
        String fullEndpoint = endpoint;
        if (!endpoint.startsWith("http")) {
            fullEndpoint = "http://" + endpoint;
        }

        S3Configuration serviceConfiguration = S3Configuration.builder()
                .pathStyleAccessEnabled(true)
                .build();

        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(fullEndpoint))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .region(Region.US_EAST_1)
                .serviceConfiguration(serviceConfiguration)
                .build();

        this.s3Presigner = S3Presigner.builder()
                .endpointOverride(URI.create(fullEndpoint))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .region(Region.US_EAST_1)
                .serviceConfiguration(serviceConfiguration)
                .build();
    }

    private void ensureBucketExists(String bucketName) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            try {
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            } catch (Exception ex) {
                throw new RuntimeException("Failed to create bucket: " + bucketName, ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to check bucket existence: " + bucketName, e);
        }
    }

    @Override
    public String getPath(String bucketName, String objectKey) {
        return endpoint + "/" + bucketName + "/" + objectKey;
    }

    @Override
    public String getPreviewUrl(String bucketName, String objectKey) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(10))
                    .getObjectRequest(getObjectRequest)
                    .build();

            return s3Presigner.presignGetObject(presignRequest).url().toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String createMultipartUpload(String bucketName, String objectKey) {
        ensureBucketExists(bucketName);
        try {
            CreateMultipartUploadRequest createMultipartUploadRequest = CreateMultipartUploadRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            CreateMultipartUploadResponse response = s3Client.createMultipartUpload(createMultipartUploadRequest);
            return response.uploadId();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create multipart upload", e);
        }
    }

    @Override
    public void completeMultipartUpload(String bucketName, String objectKey, String uploadId) {
        try {
            // List all parts to complete
            ListPartsRequest listPartsRequest = ListPartsRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .uploadId(uploadId)
                    .build();

            ListPartsResponse listPartsResponse = s3Client.listParts(listPartsRequest);
            List<CompletedPart> completedParts = new ArrayList<>();
            for (Part part : listPartsResponse.parts()) {
                completedParts.add(CompletedPart.builder()
                        .partNumber(part.partNumber())
                        .eTag(part.eTag())
                        .build());
            }

            CompletedMultipartUpload completedMultipartUpload = CompletedMultipartUpload.builder()
                    .parts(completedParts)
                    .build();

            CompleteMultipartUploadRequest completeMultipartUploadRequest = CompleteMultipartUploadRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .uploadId(uploadId)
                    .multipartUpload(completedMultipartUpload)
                    .build();

            s3Client.completeMultipartUpload(completeMultipartUploadRequest);
        } catch (Exception e) {
            throw new RuntimeException("Failed to complete multipart upload", e);
        }
    }

    @Override
    public String genPreSignUploadUrl(String bucketName, String objectKey, Map<String, String> params) {
        ensureBucketExists(bucketName);
        try {
            // For multipart upload part, we need to sign a PUT request with partNumber and uploadId
            PutObjectRequest.Builder putObjectRequestBuilder = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey);
            
            // Add params to the request? 
            // AWS SDK Presigner separates request and presign request.
            // But PutObjectRequest doesn't have 'partNumber' or 'uploadId' fields directly?
            // Wait, for UploadPart, we should use UploadPartRequest!
            
            if (params.containsKey("uploadId") && params.containsKey("partNumber")) {
                // This is a part upload
                UploadPartRequest uploadPartRequest = UploadPartRequest.builder()
                        .bucket(bucketName)
                        .key(objectKey)
                        .uploadId(params.get("uploadId"))
                        .partNumber(Integer.parseInt(params.get("partNumber")))
                        .build();
                
                // Need UploadPartPresignRequest?
                // S3Presigner.presignUploadPart() exists!
                
                software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest presignRequest = 
                        software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest.builder()
                        .signatureDuration(Duration.ofMinutes(10))
                        .uploadPartRequest(uploadPartRequest)
                        .build();
                        
                return s3Presigner.presignUploadPart(presignRequest).url().toString();
            } else {
                // Regular put object (or init? No, init is createMultipartUpload)
                // If just uploading a file directly:
                PutObjectRequest putObjectRequest = putObjectRequestBuilder.build();
                
                PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofMinutes(10))
                        .putObjectRequest(putObjectRequest)
                        .build();

                return s3Presigner.presignPutObject(presignRequest).url().toString();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public InputStream openStream(String bucketName, String objectKey) {
        try {
            return s3Client.getObject(GetObjectRequest.builder().bucket(bucketName).key(objectKey).build());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void putObject(String bucketName, String objectKey, InputStream inputStream) {
        if (bucketName == null || objectKey == null || inputStream == null) {
            return;
        }
        ensureBucketExists(bucketName);
        try {
            // We need content length for PutObject in AWS SDK?
            // RequestBody.fromInputStream requires length.
            // If unknown, we might need to read it or use a different method.
            // But usually putObject requires length.
            // For now, let's assume we can read it or use a large buffer.
            // Or use RequestBody.fromBytes if small.
            // Since we don't know the size, and fromInputStream requires it...
            // We can read available() but that's not reliable for total size.
            
            // However, the interface 'putObject' is simple.
            // If the stream is a FileInputStream, we can get size.
            // If it's a ByteArrayInputStream, we can get size.
            // If it's generic, we might have to buffer it.
            
            // Let's read into byte array for simplicity (assuming files aren't huge for this method, 
            // multipart is for huge files).
            // Or just use a reasonable length.
            
            // Actually, RequestBody.fromInputStream(inputStream, length) is strict.
            // Let's try to read all bytes.
            byte[] bytes = new byte[inputStream.available()];
            int read = inputStream.read(bytes); 
            // This is risky if available() is not total.
            // Better: readAllBytes (Java 9+). We are on Java 8?
            // Use a helper or Apache Commons IO.
            
            // Let's use a loop to read into a ByteArrayOutputStream
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            int nRead;
            byte[] data = new byte[16384];
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] byteArray = buffer.toByteArray();
            
            s3Client.putObject(PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType("application/octet-stream")
                    .build(), 
                    RequestBody.fromBytes(byteArray));
                    
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            try {
                inputStream.close();
            } catch (IOException ignored) {
            }
        }
    }
}
