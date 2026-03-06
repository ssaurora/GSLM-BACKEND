package com.datascenecontainer.publication.application;

import com.datascenecontainer.publication.interfaces.dto.PublishRequest;
import com.datascenecontainer.publication.interfaces.dto.RevokeRequest;

public interface PublicationService {
    String publish(PublishRequest request);
    void revoke(RevokeRequest request);
    void markSuccess(String publicationId);
    void markFailure(String publicationId, String reason);
    void markRevoked(String publicationId);
}
