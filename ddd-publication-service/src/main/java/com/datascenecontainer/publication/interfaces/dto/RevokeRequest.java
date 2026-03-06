package com.datascenecontainer.publication.interfaces.dto;

import lombok.Data;

@Data
public class RevokeRequest {
    private String operatorId;
    // We might need publicationId here or in the method signature. 
    // The controller passed publicationId via path variable, but application service might need a full DTO.
    // For now, I'll add publicationId to this DTO to serve as a command object too.
    private String publicationId;
}
