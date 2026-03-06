package com.datascenecontainer.publication.domain.publication.event;

import java.time.LocalDateTime;

public abstract class PublicationEvent {
    private final String publicationId;
    private final String assetId;
    private final LocalDateTime occurredOn;

    public PublicationEvent(String publicationId, String assetId) {
        this.publicationId = publicationId;
        this.assetId = assetId;
        this.occurredOn = LocalDateTime.now();
    }

    public String getPublicationId() {
        return publicationId;
    }

    public String getAssetId() {
        return assetId;
    }

    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }
}
