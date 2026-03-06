package nnu.wyz.geo.interfaces;

import nnu.wyz.geo.application.vector.GeoVectorServiceApplicationService;
import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.interfaces.dto.PublishGeoJSONDTO;
import nnu.wyz.geo.interfaces.dto.PublishShapefileDTO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

/**
 * Dubbo Service Implementation for Geo Vector Services
 * <p>
 * Exposes GeoVectorDubboService as a Dubbo RPC service.
 * Exceptions are caught and wrapped in CommonResult to be consistent with the contract.
 */
@DubboService(version = "1.0.0")
@Component
public class GeoVectorDubboServiceImpl implements GeoVectorDubboService {

    private final GeoVectorServiceApplicationService applicationService;

    public GeoVectorDubboServiceImpl(GeoVectorServiceApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Override
    public CommonResult<String> createFromShp(PublishShapefileDTO command) {
        try {
            return applicationService.createFromShp(command);
        } catch (Exception e) {
            return CommonResult.failed("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<String> createFromGeoJSON(PublishGeoJSONDTO command) {
        try {
            return applicationService.createFromGeoJSON(command);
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
