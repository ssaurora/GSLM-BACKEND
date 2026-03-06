package nnu.wyz.geo.domain.raster;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class RasterSRef {
    private String sceneId;
    private String fileId;
    private String url;
}
