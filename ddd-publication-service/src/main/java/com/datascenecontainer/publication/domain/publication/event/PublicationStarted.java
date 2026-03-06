package com.datascenecontainer.publication.domain.publication.event;

public class PublicationStarted extends PublicationEvent {
    public PublicationStarted(String publicationId, String assetId) {
        super(publicationId, assetId);
    }
}
