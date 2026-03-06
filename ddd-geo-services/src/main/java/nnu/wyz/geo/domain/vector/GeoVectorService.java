package nnu.wyz.geo.domain.vector;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.List;
import java.util.UUID;

/**
 * GeoVectorService Aggregate Root
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GeoVectorService {

    @Id
    private String id;
    private String name;
    private String type;
    private String url;
    private String fileId;
    private String geoType;
    private List<Double> center;
    private List<Double> bbox;
    private String ptName; // Postgres Table Name
    private String publisher;
    private Long ownerCount;
    private String publishTime;
    private String status;

    public GeoVectorService(String name, String type, String url, String fileId, String geoType, List<Double> center, List<Double> bbox, String ptName, String publisher) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.type = type;
        this.url = url;
        this.fileId = fileId;
        this.geoType = geoType;
        this.center = center;
        this.bbox = bbox;
        this.ptName = ptName;
        this.publisher = publisher;
        this.ownerCount = 1L;
        this.publishTime = String.valueOf(System.currentTimeMillis());
        this.status = "AVAILABLE";
    }

    public void deprecate() {
        this.status = "DELETED";
    }

    public void hydrate(String id, String name, String type, String url, String fileId, String geoType,
                        List<Double> center, List<Double> bbox, String ptName, String publisher,
                        Long ownerCount, String publishTime, String status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.url = url;
        this.fileId = fileId;
        this.geoType = geoType;
        this.center = center;
        this.bbox = bbox;
        this.ptName = ptName;
        this.publisher = publisher;
        this.ownerCount = ownerCount;
        this.publishTime = publishTime;
        this.status = status;
    }
}
