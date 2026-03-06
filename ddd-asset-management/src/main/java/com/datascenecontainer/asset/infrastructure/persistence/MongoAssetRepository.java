package com.datascenecontainer.asset.infrastructure.persistence;

import com.datascenecontainer.asset.domain.model.AssetStatus;
import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.port.AssetRepository;
import com.datascenecontainer.asset.domain.vo.AssetId;
import com.datascenecontainer.asset.domain.vo.Tag;
import com.datascenecontainer.asset.domain.vo.TagType;
import org.springframework.stereotype.Repository;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class MongoAssetRepository implements AssetRepository {
    private final MongoTemplate mongoTemplate;

    public MongoAssetRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Asset find(AssetId id) {
        if (id == null) {
            return null;
        }
        AssetDocument doc = mongoTemplate.findById(id.value(), AssetDocument.class);
        return doc == null ? null : toDomain(doc);
    }

    @Override
    public void save(Asset asset) {
        if (asset == null || asset.getId() == null) {
            return;
        }
        mongoTemplate.save(toDocument(asset));
    }

    @Override
    public List<Asset> findByCreatedUser(String createdUser) {
        if (createdUser == null || createdUser.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<AssetDocument> docs = mongoTemplate.find(
                new Query(Criteria.where("createdUser").is(createdUser)),
                AssetDocument.class
        );
        return docs.stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Asset toDomain(AssetDocument doc) {
        Asset asset = new Asset(new AssetId(doc.id));
        Set<Tag> tags = doc.tags == null
                ? java.util.Collections.emptySet()
                : doc.tags.stream()
                .filter(Objects::nonNull)
                .map(t -> new Tag(TagType.valueOf(t.type), t.value))
                .collect(Collectors.toSet());
        asset.hydrateFromPersistence(
                doc.status == null ? null : AssetStatus.valueOf(doc.status),
                tags,
                doc.md5,
                doc.fileName,
                doc.fileSuffix,
                doc.size,
                doc.previewCount,
                doc.downloadCount,
                doc.publishCount,
                doc.ownerCount,
                doc.isEnablePublish,
                doc.isPublic,
                doc.perms,
                doc.bucketName,
                doc.objectKey,
                doc.createdUser,
                doc.createdTime,
                doc.updatedTime
        );
        return asset;
    }

    private AssetDocument toDocument(Asset asset) {
        AssetDocument doc = new AssetDocument();
        doc.id = asset.getId().value();
        doc.status = asset.getStatus() == null ? null : asset.getStatus().name();
        doc.tags = asset.getTags() == null
                ? java.util.Collections.emptyList()
                : asset.getTags().stream()
                .map(t -> new TagDocument(t.type().name(), t.value()))
                .collect(Collectors.toList());
        doc.md5 = asset.getMd5();
        doc.fileName = asset.getFileName();
        doc.fileSuffix = asset.getFileSuffix();
        doc.size = asset.getSize();
        doc.previewCount = asset.getPreviewCount();
        doc.downloadCount = asset.getDownloadCount();
        doc.publishCount = asset.getPublishCount();
        doc.ownerCount = asset.getOwnerCount();
        doc.isEnablePublish = asset.getEnablePublish();
        doc.isPublic = asset.getIsPublic();
        doc.perms = asset.getPerms();
        doc.bucketName = asset.getBucketName();
        doc.objectKey = asset.getObjectKey();
        doc.createdUser = asset.getCreatedUser();
        doc.createdTime = asset.getCreatedTime();
        doc.updatedTime = asset.getUpdatedTime();
        return doc;
    }

    @Document(collection = "assets")
    private static class AssetDocument {
        @Id
        private String id;
        private String status;
        private List<TagDocument> tags;

        private String md5;
        private String fileName;
        private String fileSuffix;
        private Long size;
        private Long previewCount;
        private Long downloadCount;
        private Long publishCount;
        private Long ownerCount;
        private Boolean isEnablePublish;
        private Boolean isPublic;
        private Integer perms;
        private String bucketName;
        private String objectKey;
        private String createdUser;
        private String createdTime;
        private String updatedTime;
    }

    private static class TagDocument {
        private String type;
        private String value;

        private TagDocument() {
        }

        private TagDocument(String type, String value) {
            this.type = type;
            this.value = value;
        }
    }
}
