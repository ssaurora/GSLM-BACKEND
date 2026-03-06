package nnu.wyz.geo.domain.vector;

import java.util.Optional;

public interface GeoVectorServiceRepository {
    void save(GeoVectorService service);
    Optional<GeoVectorService> findById(String id);
    void delete(String id);
}
