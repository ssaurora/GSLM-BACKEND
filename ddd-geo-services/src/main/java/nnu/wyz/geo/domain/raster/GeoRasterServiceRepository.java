package nnu.wyz.geo.domain.raster;

import java.util.Optional;

public interface GeoRasterServiceRepository {
    void save(GeoRasterService service);
    Optional<GeoRasterService> findById(String id);
    void delete(String id);
}
