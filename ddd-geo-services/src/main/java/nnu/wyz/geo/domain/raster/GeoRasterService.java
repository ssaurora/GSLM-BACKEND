package nnu.wyz.geo.domain.raster;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GeoRasterService Aggregate Root
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GeoRasterService {

    @Id
    private String id;
    private String name;
    private String type; // Image or TMS
    private String url;
    private String fileId;
    private String oriFileId;
    private List<Double> bbox;
    private String publisher;
    private Long ownerCount;
    private String publishTime;
    
    // To be moved to Scene Context
    private List<RasterSRef> references;
    
    private String status;

    public GeoRasterService(String name, String type, String url, String fileId, String oriFileId, List<Double> bbox, String publisher) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.type = type;
        this.url = url;
        this.fileId = fileId;
        this.oriFileId = oriFileId;
        this.bbox = bbox;
        this.publisher = publisher;
        this.ownerCount = 1L;
        this.publishTime = String.valueOf(System.currentTimeMillis());
        this.references = new ArrayList<>();
        this.status = "AVAILABLE";
    }

    public void deprecate() {
        this.status = "DELETED";
    }

    // Business methods
    public void addReference(String sceneId, String fileId, String url) {
        if (this.references == null) {
            this.references = new ArrayList<>();
        }
        this.references.add(new RasterSRef(sceneId, fileId, url));
    }
    
    public void removeReference(String sceneId) {
        if (this.references != null) {
            this.references.removeIf(ref -> ref.getSceneId().equals(sceneId));
        }
    }

    public void hydrate(String id, String name, String type, String url, String fileId, String oriFileId, 
                        List<Double> bbox, String publisher, Long ownerCount, String publishTime, 
                        List<RasterSRef> references, String status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.url = url;
        this.fileId = fileId;
        this.oriFileId = oriFileId;
        this.bbox = bbox;
        this.publisher = publisher;
        this.ownerCount = ownerCount;
        this.publishTime = publishTime;
        this.references = references != null ? references : new ArrayList<>();
        this.status = status;
    }
}
