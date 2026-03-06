package nnu.wyz.geo.application.raster;

import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.domain.raster.GeoRasterService;
import nnu.wyz.geo.domain.raster.GeoRasterServiceRepository;
import nnu.wyz.geo.interfaces.dto.PublishImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2ImageDTO;
import nnu.wyz.geo.interfaces.dto.PublishTiff2TMSDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GeoRasterServiceApplicationService {

    @Autowired
    private GeoRasterServiceRepository repository;

    @Transactional
    public CommonResult<String> createFromImage(PublishImageDTO command) {
        // Domain Logic: Create Aggregate
        // In a real implementation, we would call an Infrastructure Service to get the URL
        String generatedUrl = "http://minio-host/" + command.getFileId(); 
        
        GeoRasterService service = new GeoRasterService(
                command.getName(),
                "image",
                generatedUrl,
                command.getFileId(),
                null,
                command.getBbox(),
                command.getUserId()
        );

        repository.save(service);
        return CommonResult.success(service.getId());
    }
    
    @Transactional
    public CommonResult<String> createFromTiff(PublishTiff2ImageDTO command) {
         // Complex logic involving Python/Docker should be delegated to Infrastructure Service
         // Then create the Aggregate
         return CommonResult.success("pending-migration-of-docker-logic");
    }
    
    @Transactional
    public CommonResult<String> createFromTiffTMS(PublishTiff2TMSDTO command) {
         return CommonResult.success("pending-migration-of-tms-logic");
    }

    @Transactional
    public CommonResult<String> deprecate(String serviceId, String userId) {
        Optional<GeoRasterService> serviceOpt = repository.findById(serviceId);
        if (serviceOpt.isPresent()) {
            GeoRasterService service = serviceOpt.get();
            service.deprecate();
            repository.save(service);
            return CommonResult.success("Service deprecated");
        } else {
            return CommonResult.failed("Service not found");
        }
    }
}
