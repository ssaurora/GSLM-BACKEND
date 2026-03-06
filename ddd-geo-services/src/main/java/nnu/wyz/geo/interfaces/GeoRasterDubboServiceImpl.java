package nnu.wyz.geo.interfaces;

import nnu.wyz.geo.application.raster.GeoRasterServiceApplicationService;
import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.interfaces.dto.PublishImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2ImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2TMSDTO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

/**
 * Dubbo Service Implementation for Geo Raster Services
 * <p>
 * Exposes GeoRasterDubboService as a Dubbo RPC service.
 * Exceptions are caught and wrapped in CommonResult to be consistent with the contract.
 */
@DubboService(version = "1.0.0")
@Component
public class GeoRasterDubboServiceImpl implements GeoRasterDubboService {

    private final GeoRasterServiceApplicationService applicationService;

    public GeoRasterDubboServiceImpl(GeoRasterServiceApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Override
    public CommonResult<String> createFromImage(PublishImageDTO command) {
        try {
            return applicationService.createFromImage(command);
        } catch (Exception e) {
            return CommonResult.failed("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<String> createFromTiff(PublishTiff2ImageDTO command) {
        try {
            return applicationService.createFromTiff(command);
        } catch (Exception e) {
            return CommonResult.failed("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<String> createFromTiffTMS(PublishTiff2TMSDTO command) {
        try {
            return applicationService.createFromTiffTMS(command);
        } catch (Exception e) {
            return CommonResult.failed("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<String> deprecate(String userId, String serviceId) {
        try {
            return applicationService.deprecate(serviceId, userId);
        } catch (Exception e) {
            return CommonResult.failed("Internal system error: " + e.getMessage());
        }
    }
}
