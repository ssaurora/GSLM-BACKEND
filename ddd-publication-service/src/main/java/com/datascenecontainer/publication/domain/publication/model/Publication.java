package com.datascenecontainer.publication.domain.publication.model;

import com.datascenecontainer.publication.domain.publication.event.*;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Getter
@Document(collection = "publications")
public class Publication {

    @Id
    private String id;
    private String assetId;
    private String publisherId;
    private PublicationType type;
    private PublicationStatus status;
    private String failReason;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private LocalDateTime revokedAt;

    @Transient
    private final List<PublicationEvent> domainEvents = new ArrayList<>();

    // Private constructor for persistence
    private Publication() {}

    public Publication(String assetId, String publisherId, PublicationType type) {
        this.id = UUID.randomUUID().toString();
        this.assetId = assetId;
        this.publisherId = publisherId;
        this.type = type;
        this.status = PublicationStatus.DRAFT;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // State Machine Transitions

    public void publish() {
        if (this.status != PublicationStatus.DRAFT && this.status != PublicationStatus.FAILED) {
            throw new IllegalStateException("Cannot publish from state: " + this.status);
        }
        this.status = PublicationStatus.PUBLISHING;
        this.failReason = null;
        this.updatedAt = LocalDateTime.now();
        registerEvent(new PublicationStarted(this.id, this.assetId));
    }

    public void success() {
        if (this.status != PublicationStatus.PUBLISHING && this.status != PublicationStatus.UPDATING) {
            throw new IllegalStateException("Cannot mark success from state: " + this.status);
        }
        this.status = PublicationStatus.ACTIVE;
        this.publishedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        registerEvent(new PublicationActivated(this.id, this.assetId));
    }

    public void fail(String reason) {
        if (this.status != PublicationStatus.PUBLISHING && this.status != PublicationStatus.UPDATING) {
            throw new IllegalStateException("Cannot mark failure from state: " + this.status);
        }
        this.status = PublicationStatus.FAILED;
        this.failReason = reason;
        this.updatedAt = LocalDateTime.now();
        registerEvent(new PublicationFailed(this.id, this.assetId, reason));
    }

    public void revoke() {
        if (this.status != PublicationStatus.ACTIVE && this.status != PublicationStatus.SUSPENDED) {
            throw new IllegalStateException("Cannot revoke from state: " + this.status);
        }
        this.status = PublicationStatus.REVOKING;
        this.updatedAt = LocalDateTime.now();
        // No event yet, until revocation is complete
    }

    public void completeRevoke() {
        if (this.status != PublicationStatus.REVOKING) {
            throw new IllegalStateException("Cannot complete revoke from state: " + this.status);
        }
        this.status = PublicationStatus.REVOKED;
        this.revokedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        registerEvent(new PublicationRevoked(this.id, this.assetId));
    }

    public void suspend() {
        if (this.status != PublicationStatus.ACTIVE) {
            throw new IllegalStateException("Cannot suspend from state: " + this.status);
        }
        this.status = PublicationStatus.SUSPENDED;
        this.updatedAt = LocalDateTime.now();
        // Maybe an event here too, but not specified in the main flow
    }

    public void resume() {
        if (this.status != PublicationStatus.SUSPENDED) {
            throw new IllegalStateException("Cannot resume from state: " + this.status);
        }
        this.status = PublicationStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void update() {
        if (this.status != PublicationStatus.ACTIVE) {
            throw new IllegalStateException("Cannot update from state: " + this.status);
        }
        this.status = PublicationStatus.UPDATING;
        this.updatedAt = LocalDateTime.now();
    }

    protected void registerEvent(PublicationEvent event) {
        this.domainEvents.add(event);
    }

    public List<PublicationEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }
    
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}
