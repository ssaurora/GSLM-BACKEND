package com.datascenecontainer.scene.domain.analysis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DatasetRef {
    private String datasetId;
    private String name;
    private String uri;
}
