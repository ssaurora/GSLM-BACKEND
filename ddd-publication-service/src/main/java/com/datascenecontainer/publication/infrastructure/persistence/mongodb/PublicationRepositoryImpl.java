package com.datascenecontainer.publication.infrastructure.persistence.mongodb;

import com.datascenecontainer.publication.domain.publication.model.Publication;
import com.datascenecontainer.publication.domain.publication.port.PublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PublicationRepositoryImpl implements PublicationRepository {

    private final SpringDataPublicationRepository springDataPublicationRepository;

    @Override
    public Publication save(Publication publication) {
        return springDataPublicationRepository.save(publication);
    }

    @Override
    public Optional<Publication> findById(String id) {
        return springDataPublicationRepository.findById(id);
    }

    @Override
    public Optional<Publication> findByAssetId(String assetId) {
        return springDataPublicationRepository.findByAssetId(assetId);
    }
}
