package nnu.wyz.geo.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.interfaces.dto.PublishImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2ImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2TMSDTO;

/**
 * Geo Raster Service API Contract
 * <p>
 * Defines the microservice interface standards for raster data services.
 */
@Tag(name = "GeoRasterService", description = "Geo Raster Service - Provides raster data publication and management")
public interface GeoRasterDubboService {

    @Operation(summary = "Create from Image", description = "Publish a raster service from an image file")
    CommonResult<String> createFromImage(@Parameter(description = "Publish Image Command", required = true) PublishImageDTO command);

    @Operation(summary = "Create from TIFF as Image", description = "Publish a raster service from a TIFF file as image")
    CommonResult<String> createFromTiff(@Parameter(description = "Publish TIFF Image Command", required = true) PublishTiff2ImageDTO command);

    @Operation(summary = "Create from TIFF as TMS", description = "Publish a raster service from a TIFF file as TMS")
    CommonResult<String> createFromTiffTMS(@Parameter(description = "Publish TIFF TMS Command", required = true) PublishTiff2TMSDTO command);

    @Operation(summary = "Deprecate Service", description = "Deprecate an existing raster service")
    CommonResult<String> deprecate(
            @Parameter(description = "User ID", required = true) String userId,
            @Parameter(description = "Service ID", required = true) String serviceId
    );
}
