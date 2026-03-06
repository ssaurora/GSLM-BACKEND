package com.datascenecontainer.catalog.infrastructure.persistence;

import com.datascenecontainer.catalog.domain.model.Catalog;
import com.datascenecontainer.catalog.domain.model.CatalogNodeRef;
import com.datascenecontainer.catalog.domain.port.CatalogRepository;
import com.datascenecontainer.catalog.domain.vo.CatalogId;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.NodeType;
import com.datascenecontainer.catalog.domain.vo.UserId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class MongoCatalogRepository implements CatalogRepository {
    private static final String COLLECTION = "dscCatalog";

    private final MongoTemplate mongoTemplate;

    public MongoCatalogRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Catalog findById(CatalogId id) {
        if (id == null) {
            return null;
        }
        CatalogDocument doc = mongoTemplate.findById(id.value(), CatalogDocument.class, COLLECTION);
        return doc == null ? null : doc.toDomain();
    }

    @Override
    public Catalog findByUserIdAndParentSentinel(UserId userId, String parentSentinel) {
        if (userId == null || parentSentinel == null || parentSentinel.trim().isEmpty()) {
            return null;
        }
        Query query = new Query(Criteria.where("userId").is(userId.value()).and("parent").is(parentSentinel.trim()));
        CatalogDocument doc = mongoTemplate.findOne(query, CatalogDocument.class, COLLECTION);
        return doc == null ? null : doc.toDomain();
    }

    @Override
    public boolean existsFolderWithName(UserId userId, CatalogId parentId, CatalogName name) {
        if (userId == null || parentId == null || name == null) {
            return false;
        }
        Query query = new Query(Criteria.where("userId").is(userId.value())
                .and("parent").is(parentId.value())
                .and("name").is(name.value()));
        return mongoTemplate.exists(query, CatalogDocument.class, COLLECTION);
    }

    @Override
    public void save(Catalog catalog) {
        if (catalog == null) {
            return;
        }
        mongoTemplate.save(CatalogDocument.fromDomain(catalog), COLLECTION);
    }

    @Override
    public void deleteById(CatalogId id) {
        if (id == null) {
            return;
        }
        Query query = new Query(Criteria.where("_id").is(id.value()));
        mongoTemplate.remove(query, CatalogDocument.class, COLLECTION);
    }

    @Document(collection = COLLECTION)
    public static class CatalogDocument {
        @Id
        public String id;
        public String userId;
        public String name;
        public long total;
        public int level;
        public String parent;
        public List<CatalogNodeDocument> children;
        public Instant createdAt;
        public Instant updatedAt;
        public String taskId;

        public Catalog toDomain() {
            List<CatalogNodeRef> refs = children == null ? new ArrayList<>() : children.stream()
                    .map(CatalogNodeDocument::toDomain)
                    .collect(Collectors.toList());
            return Catalog.reconstitute(
                    new CatalogId(id),
                    new UserId(userId),
                    new CatalogName(name),
                    new CatalogId(parent),
                    level,
                    taskId,
                    createdAt,
                    updatedAt,
                    refs
            );
        }

        public static CatalogDocument fromDomain(Catalog catalog) {
            CatalogDocument doc = new CatalogDocument();
            doc.id = catalog.id().value();
            doc.userId = catalog.userId().value();
            doc.name = catalog.name().value();
            doc.total = catalog.total();
            doc.level = catalog.level();
            doc.parent = catalog.parentId().value();
            doc.createdAt = catalog.createdAt();
            doc.updatedAt = catalog.updatedAt();
            doc.taskId = catalog.taskId();
            doc.children = catalog.children().stream().map(CatalogNodeDocument::fromDomain).collect(Collectors.toList());
            return doc;
        }
    }

    public static class CatalogNodeDocument {
        public String id;
        public String name;
        public String type;
        public Instant updatedAt;
        public Long size;

        public CatalogNodeRef toDomain() {
            return new CatalogNodeRef(
                    id,
                    new CatalogName(name),
                    NodeType.fromLegacyType(type),
                    updatedAt,
                    size
            );
        }

        public static CatalogNodeDocument fromDomain(CatalogNodeRef ref) {
            CatalogNodeDocument d = new CatalogNodeDocument();
            d.id = ref.id();
            d.name = ref.name().value();
            d.type = ref.type().toLegacyType();
            d.updatedAt = ref.updatedAt();
            d.size = ref.size();
            return d;
        }
    }
}

