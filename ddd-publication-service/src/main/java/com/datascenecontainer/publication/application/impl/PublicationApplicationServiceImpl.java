package com.datascenecontainer.publication.application.impl;

import com.datascenecontainer.publication.application.PublicationService;
import com.datascenecontainer.publication.interfaces.dto.PublishRequest;
import com.datascenecontainer.publication.interfaces.dto.RevokeRequest;
import com.datascenecontainer.publication.domain.publication.port.AssetAclService;
import com.datascenecontainer.publication.domain.publication.model.Publication;
import com.datascenecontainer.publication.domain.publication.port.PublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublicationApplicationServiceImpl implements PublicationService {

    private final PublicationRepository publicationRepository;
    private final AssetAclService assetAclService;
    
    @Override
    @Transactional
    public String publish(PublishRequest request) {
        // 1. Check Constraint (Asset Domain)
        if (!assetAclService.canPublish(request.getAssetId())) {
            throw new IllegalArgumentException("Asset cannot be published: " + assetAclService.getViolationReason(request.getAssetId()));
        }

        // 2. Check if already exists (Idempotency)
        // logic omitted for brevity

        // 3. Create Publication (DRAFT)
        Publication publication = new Publication(request.getAssetId(), request.getPublisherId(), request.getType());

        // 4. Transition to PUBLISHING
        publication.publish();

        // 5. Save
        publicationRepository.save(publication);

        return publication.getId();
    }

    @Override
    @Transactional
    public void revoke(RevokeRequest request) {
        Publication publication = publicationRepository.findById(request.getPublicationId())
                .orElseThrow(() -> new IllegalArgumentException("Publication not found"));

        // 1. Transition to REVOKING
        publication.revoke();
        publicationRepository.save(publication);

        // 2. Trigger revocation process (async)
    }
    
    // Callbacks for Async Process (Saga)
    
    @Override
    @Transactional
    public void markSuccess(String publicationId) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Publication not found"));
        publication.success();
        publicationRepository.save(publication);
        
        // Callback to Asset Domain to update isPublic status
        assetAclService.updatePublicStatus(publication.getAssetId(), true);
    }

    @Override
    @Transactional
    public void markFailure(String publicationId, String reason) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Publication not found"));
        publication.fail(reason);
        publicationRepository.save(publication);
    }
    
    @Override
    @Transactional
    public void markRevoked(String publicationId) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Publication not found"));
        publication.completeRevoke();
        publicationRepository.save(publication);

        // Callback to Asset Domain to update isPublic status
        assetAclService.updatePublicStatus(publication.getAssetId(), false);
    }
}
