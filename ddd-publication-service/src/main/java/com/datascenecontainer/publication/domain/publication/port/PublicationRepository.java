package com.datascenecontainer.publication.domain.publication.port;

import com.datascenecontainer.publication.domain.publication.model.Publication;
import java.util.Optional;

public interface PublicationRepository {
    Publication save(Publication publication);
    Optional<Publication> findById(String id);
    Optional<Publication> findByAssetId(String assetId);
}
