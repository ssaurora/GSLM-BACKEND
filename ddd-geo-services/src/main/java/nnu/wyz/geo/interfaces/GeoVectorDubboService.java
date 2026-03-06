package nnu.wyz.geo.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.interfaces.dto.PublishGeoJSONDTO;
import nnu.wyz.geo.interfaces.dto.PublishShapefileDTO;

/**
 * Geo Vector Service API Contract
 * <p>
 * Defines the microservice interface standards for vector data services.
 */
@Tag(name = "GeoVectorService", description = "Geo Vector Service - Provides vector data publication and management")
public interface GeoVectorDubboService {

    @Operation(summary = "Create from Shapefile", description = "Publish a vector service from a Shapefile")
    CommonResult<String> createFromShp(@Parameter(description = "Publish Shapefile Command", required = true) PublishShapefileDTO command);

    @Operation(summary = "Create from GeoJSON", description = "Publish a vector service from GeoJSON data")
    CommonResult<String> createFromGeoJSON(@Parameter(description = "Publish GeoJSON Command", required = true) PublishGeoJSONDTO command);

    @Operation(summary = "Deprecate Service", description = "Deprecate an existing vector service")
    CommonResult<String> deprecate(
            @Parameter(description = "User ID", required = true) String userId,
            @Parameter(description = "Service ID", required = true) String serviceId
    );
}
