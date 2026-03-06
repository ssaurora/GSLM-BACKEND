package com.datascenecontainer.publication.domain.publication.event;

public class PublicationFailed extends PublicationEvent {
    private final String reason;

    public PublicationFailed(String publicationId, String assetId, String reason) {
        super(publicationId, assetId);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
