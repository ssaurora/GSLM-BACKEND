package com.datascenecontainer.publication.domain.publication.event;

public class PublicationActivated extends PublicationEvent {
    public PublicationActivated(String publicationId, String assetId) {
        super(publicationId, assetId);
    }
}
