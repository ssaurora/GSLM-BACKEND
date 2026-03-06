package nnu.wyz.geo.infrastructure.persistence;

import nnu.wyz.geo.domain.raster.GeoRasterService;
import nnu.wyz.geo.domain.raster.GeoRasterServiceRepository;
import nnu.wyz.geo.domain.raster.RasterSRef;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class MongoGeoRasterServiceRepository implements GeoRasterServiceRepository {

    private final MongoTemplate mongoTemplate;

    public MongoGeoRasterServiceRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void save(GeoRasterService service) {
        if (service == null) return;
        mongoTemplate.save(toDocument(service));
    }

    @Override
    public Optional<GeoRasterService> findById(String id) {
        GeoRasterServiceDocument doc = mongoTemplate.findById(id, GeoRasterServiceDocument.class);
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public void delete(String id) {
        mongoTemplate.remove(new org.springframework.data.mongodb.core.query.Query(
                org.springframework.data.mongodb.core.query.Criteria.where("id").is(id)), 
                GeoRasterServiceDocument.class);
    }

    private GeoRasterService toDomain(GeoRasterServiceDocument doc) {
        GeoRasterService service = new GeoRasterService();
        List<RasterSRef> refs = doc.references != null ? doc.references.stream()
                .map(r -> new RasterSRef(r.sceneId, r.fileId, r.url))
                .collect(Collectors.toList()) : null;
        
        service.hydrate(doc.id, doc.name, doc.type, doc.url, doc.fileId, doc.oriFileId, 
                doc.bbox, doc.publisher, doc.ownerCount, doc.publishTime, refs, doc.status);
        return service;
    }

    private GeoRasterServiceDocument toDocument(GeoRasterService service) {
        GeoRasterServiceDocument doc = new GeoRasterServiceDocument();
        doc.id = service.getId();
        doc.name = service.getName();
        doc.type = service.getType();
        doc.url = service.getUrl();
        doc.fileId = service.getFileId();
        doc.oriFileId = service.getOriFileId();
        doc.bbox = service.getBbox();
        doc.publisher = service.getPublisher();
        doc.ownerCount = service.getOwnerCount();
        doc.publishTime = service.getPublishTime();
        doc.status = service.getStatus();
        if (service.getReferences() != null) {
            doc.references = service.getReferences().stream()
                    .map(r -> new RasterSRefDocument(r.getSceneId(), r.getFileId(), r.getUrl()))
                    .collect(Collectors.toList());
        }
        return doc;
    }

    @Document(collection = "geo_raster_services")
    private static class GeoRasterServiceDocument {
        @Id
        private String id;
        private String name;
        private String type;
        private String url;
        private String fileId;
        private String oriFileId;
        private List<Double> bbox;
        private String publisher;
        private Long ownerCount;
        private String publishTime;
        private List<RasterSRefDocument> references;
        private String status;
    }

    private static class RasterSRefDocument {
        private String sceneId;
        private String fileId;
        private String url;

        public RasterSRefDocument() {}

        public RasterSRefDocument(String sceneId, String fileId, String url) {
            this.sceneId = sceneId;
            this.fileId = fileId;
            this.url = url;
        }
    }
}
