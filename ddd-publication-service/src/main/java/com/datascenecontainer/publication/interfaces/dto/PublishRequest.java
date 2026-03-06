package com.datascenecontainer.publication.interfaces.dto;

import com.datascenecontainer.publication.domain.publication.model.PublicationType;
import lombok.Data;

@Data
public class PublishRequest {
    private String assetId;
    private String publisherId;
    private PublicationType type;
}
