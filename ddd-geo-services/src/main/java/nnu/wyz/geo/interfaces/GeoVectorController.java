package nnu.wyz.geo.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.application.vector.GeoVectorServiceApplicationService;
import nnu.wyz.geo.interfaces.dto.PublishGeoJSONDTO;
import nnu.wyz.geo.interfaces.dto.PublishShapefileDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/dsc/vector")
public class GeoVectorController {

    @Autowired
    private GeoVectorServiceApplicationService applicationService;

    @PostMapping(value = "/shp")
    @Operation(summary = "Create Vector Service from Shapefile")
    public CommonResult<String> createFromShp(@RequestBody PublishShapefileDTO command) {
        return applicationService.createFromShp(command);
    }

    @PostMapping(value = "/geojson")
    public CommonResult<String> createFromGeoJSON(@RequestBody PublishGeoJSONDTO command) {
        return applicationService.createFromGeoJSON(command);
    }

    @DeleteMapping(value = "/{userId}/{serviceId}")
    public CommonResult<String> deprecate(@PathVariable String userId, @PathVariable String serviceId) {
        return applicationService.deprecate(serviceId, userId);
    }
}
