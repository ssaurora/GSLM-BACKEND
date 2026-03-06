package com.datascenecontainer.asset.infrastructure.persistence;

import com.datascenecontainer.asset.domain.model.SysUploadTask;
import com.datascenecontainer.asset.domain.port.UploadTaskRepository;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class MongoUploadTaskRepository implements UploadTaskRepository {
    private final MongoTemplate mongoTemplate;

    public MongoUploadTaskRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public SysUploadTask findByTaskId(String taskId) {
        if (taskId == null) {
            return null;
        }
        UploadTaskDocument doc = mongoTemplate.findById(taskId, UploadTaskDocument.class);
        if (doc == null) {
            doc = mongoTemplate.findOne(new Query(Criteria.where("id").is(taskId)), UploadTaskDocument.class);
        }
        return doc == null ? null : doc.toDomain();
    }

    @Override
    public SysUploadTask findByUploaderAndIdentifier(String uploader, String identifier) {
        UploadTaskDocument doc = mongoTemplate.findOne(
                new Query(Criteria.where("uploader").is(uploader).and("fileIdentifier").is(identifier)),
                UploadTaskDocument.class
        );
        return doc == null ? null : doc.toDomain();
    }

    @Override
    public void save(SysUploadTask task, boolean finished) {
        if (task == null || task.getUploader() == null || task.getFileIdentifier() == null) {
            return;
        }
        UploadTaskDocument doc = UploadTaskDocument.fromDomain(task, finished);
        mongoTemplate.save(doc);
    }

    @Override
    public boolean isFinished(String uploader, String identifier) {
        UploadTaskDocument doc = mongoTemplate.findOne(
                new Query(Criteria.where("uploader").is(uploader).and("fileIdentifier").is(identifier)),
                UploadTaskDocument.class
        );
        return doc != null && Boolean.TRUE.equals(doc.finished);
    }

    @Override
    public void markFinished(String uploader, String identifier) {
        UploadTaskDocument doc = mongoTemplate.findOne(
                new Query(Criteria.where("uploader").is(uploader).and("fileIdentifier").is(identifier)),
                UploadTaskDocument.class
        );
        if (doc == null) {
            return;
        }
        doc.finished = true;
        mongoTemplate.save(doc);
    }

    @Override
    public List<SysUploadTask> findAllByFileId(String fileId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<UploadTaskDocument> docs = mongoTemplate.find(
                new Query(Criteria.where("fileId").is(fileId)),
                UploadTaskDocument.class
        );
        return docs.stream().map(UploadTaskDocument::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteAllByFileId(String fileId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            return;
        }
        mongoTemplate.remove(new Query(Criteria.where("fileId").is(fileId)), UploadTaskDocument.class);
    }

    @Document(collection = "upload_tasks")
    private static class UploadTaskDocument {
        @Id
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
        private Boolean finished;

        private SysUploadTask toDomain() {
            return new SysUploadTask()
                    .setId(id)
                    .setUploadId(uploadId)
                    .setFileId(fileId)
                    .setFileIdentifier(fileIdentifier)
                    .setFileName(fileName)
                    .setBucketName(bucketName)
                    .setObjectKey(objectKey)
                    .setTotalSize(totalSize)
                    .setChunkSize(chunkSize)
                    .setChunkNum(chunkNum)
                    .setUploader(uploader);
        }

        private static UploadTaskDocument fromDomain(SysUploadTask task, boolean finished) {
            UploadTaskDocument doc = new UploadTaskDocument();
            doc.id = task.getId();
            doc.uploadId = task.getUploadId();
            doc.fileId = task.getFileId();
            doc.fileIdentifier = task.getFileIdentifier();
            doc.fileName = task.getFileName();
            doc.bucketName = task.getBucketName();
            doc.objectKey = task.getObjectKey();
            doc.totalSize = task.getTotalSize();
            doc.chunkSize = task.getChunkSize();
            doc.chunkNum = task.getChunkNum();
            doc.uploader = task.getUploader();
            doc.finished = finished;
            return doc;
        }
    }
}
