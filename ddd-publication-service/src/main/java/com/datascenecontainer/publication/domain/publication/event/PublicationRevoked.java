package com.datascenecontainer.publication.domain.publication.event;

public class PublicationRevoked extends PublicationEvent {
    public PublicationRevoked(String publicationId, String assetId) {
        super(publicationId, assetId);
    }
}
