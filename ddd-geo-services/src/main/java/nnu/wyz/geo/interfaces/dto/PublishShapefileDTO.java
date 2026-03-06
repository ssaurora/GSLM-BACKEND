package nnu.wyz.geo.interfaces.dto;

import lombok.Data;

@Data
public class PublishShapefileDTO {
    private String userId;
    private String name;
    private String fileId;
    private String catalogId;
    private String srid;
    private String code;
}
