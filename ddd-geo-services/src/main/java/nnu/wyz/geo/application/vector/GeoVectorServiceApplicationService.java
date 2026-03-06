package nnu.wyz.geo.application.vector;

import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.domain.vector.GeoVectorService;
import nnu.wyz.geo.domain.vector.GeoVectorServiceRepository;
import nnu.wyz.geo.interfaces.dto.PublishGeoJSONDTO;
import nnu.wyz.geo.interfaces.dto.PublishShapefileDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GeoVectorServiceApplicationService {

    @Autowired
    private GeoVectorServiceRepository repository;

    @Transactional
    public CommonResult<String> createFromShp(PublishShapefileDTO command) {
        // Logic to import Shapefile to PG would happen in Infrastructure Service
        // Then create Aggregate
        
        GeoVectorService service = new GeoVectorService(
            command.getName(),
            "vector",
            "http://vector-url", // Placeholder
            command.getFileId(),
            "Polygon", // Placeholder, should be detected
            null, // center
            null, // bbox
            "pg_table_name", // Placeholder
            command.getUserId()
        );
        
        repository.save(service);
        return CommonResult.success(service.getId());
    }

    @Transactional
    public CommonResult<String> createFromGeoJSON(PublishGeoJSONDTO command) {
         return CommonResult.success("pending-migration");
    }

    @Transactional
    public CommonResult<String> deprecate(String serviceId, String userId) {
        Optional<GeoVectorService> serviceOpt = repository.findById(serviceId);
        if (serviceOpt.isPresent()) {
            GeoVectorService service = serviceOpt.get();
            service.deprecate();
            repository.save(service);
            return CommonResult.success("Service deprecated");
        } else {
            return CommonResult.failed("Service not found");
        }
    }
}
