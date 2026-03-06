package nnu.wyz.geo.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.application.raster.GeoRasterServiceApplicationService;
import nnu.wyz.geo.interfaces.dto.PublishImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2ImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2TMSDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/dsc/raster")
public class GeoRasterController {

    @Autowired
    private GeoRasterServiceApplicationService applicationService;

    @PostMapping(value = "/image")
    @Operation(summary = "Create Raster Service from Image")
    public CommonResult<String> createFromImage(@RequestBody PublishImageDTO command) {
        return applicationService.createFromImage(command);
    }

    @PostMapping(value = "/tiff/image")
    public CommonResult<String> createFromTiff(@RequestBody PublishTiff2ImageDTO command) {
        return applicationService.createFromTiff(command);
    }

    @PostMapping(value = "/tiff/tms")
    public CommonResult<String> createFromTiffTMS(@RequestBody PublishTiff2TMSDTO command) {
        return applicationService.createFromTiffTMS(command);
    }

    @DeleteMapping(value = "/{userId}/{serviceId}")
    public CommonResult<String> deprecate(@PathVariable String userId, @PathVariable String serviceId) {
        return applicationService.deprecate(serviceId, userId);
    }
}
