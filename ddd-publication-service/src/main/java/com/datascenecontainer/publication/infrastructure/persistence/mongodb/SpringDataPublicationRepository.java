package com.datascenecontainer.publication.infrastructure.persistence.mongodb;

import com.datascenecontainer.publication.domain.publication.model.Publication;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringDataPublicationRepository extends MongoRepository<Publication, String> {
    Optional<Publication> findByAssetId(String assetId);
}
