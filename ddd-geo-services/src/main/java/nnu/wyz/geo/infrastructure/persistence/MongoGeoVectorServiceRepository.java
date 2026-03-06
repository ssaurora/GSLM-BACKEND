package nnu.wyz.geo.infrastructure.persistence;

import nnu.wyz.geo.domain.vector.GeoVectorService;
import nnu.wyz.geo.domain.vector.GeoVectorServiceRepository;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MongoGeoVectorServiceRepository implements GeoVectorServiceRepository {

    private final MongoTemplate mongoTemplate;

    public MongoGeoVectorServiceRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void save(GeoVectorService service) {
        if (service == null) return;
        mongoTemplate.save(toDocument(service));
    }

    @Override
    public Optional<GeoVectorService> findById(String id) {
        GeoVectorServiceDocument doc = mongoTemplate.findById(id, GeoVectorServiceDocument.class);
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public void delete(String id) {
        mongoTemplate.remove(new org.springframework.data.mongodb.core.query.Query(
                org.springframework.data.mongodb.core.query.Criteria.where("id").is(id)), 
                GeoVectorServiceDocument.class);
    }

    private GeoVectorService toDomain(GeoVectorServiceDocument doc) {
        GeoVectorService service = new GeoVectorService();
        service.hydrate(doc.id, doc.name, doc.type, doc.url, doc.fileId, doc.geoType, 
                doc.center, doc.bbox, doc.ptName, doc.publisher, doc.ownerCount, doc.publishTime, doc.status);
        return service;
    }

    private GeoVectorServiceDocument toDocument(GeoVectorService service) {
        GeoVectorServiceDocument doc = new GeoVectorServiceDocument();
        doc.id = service.getId();
        doc.name = service.getName();
        doc.type = service.getType();
        doc.url = service.getUrl();
        doc.fileId = service.getFileId();
        doc.geoType = service.getGeoType();
        doc.center = service.getCenter();
        doc.bbox = service.getBbox();
        doc.ptName = service.getPtName();
        doc.publisher = service.getPublisher();
        doc.ownerCount = service.getOwnerCount();
        doc.publishTime = service.getPublishTime();
        doc.status = service.getStatus();
        return doc;
    }

    @Document(collection = "geo_vector_services")
    private static class GeoVectorServiceDocument {
        @Id
        private String id;
        private String name;
        private String type;
        private String url;
        private String fileId;
        private String geoType;
        private List<Double> center;
        private List<Double> bbox;
        private String ptName;
        private String publisher;
        private Long ownerCount;
        private String publishTime;
        private String status;
    }
}
