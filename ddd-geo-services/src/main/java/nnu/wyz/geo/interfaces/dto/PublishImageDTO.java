package nnu.wyz.geo.interfaces.dto;

import lombok.Data;
import java.util.List;

@Data
public class PublishImageDTO {
    private String userId;
    private String fileId;
    private String name;
    private List<Double> bbox;
}
