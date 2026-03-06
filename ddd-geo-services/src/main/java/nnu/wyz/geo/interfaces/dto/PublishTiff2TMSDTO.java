package nnu.wyz.geo.interfaces.dto;

import lombok.Data;
// import javax.validation.constraints.NotNull; // Jakarta Migration

@Data
public class PublishTiff2TMSDTO {
    // @NotNull(message = "用户ID不能为空")
    private String userId;
    private String serviceName;
    private String tifFileId;
    private String tilesZipId;
}
