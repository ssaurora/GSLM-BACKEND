package com.datascenecontainer.workflow.domain.processingscene.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessingNode {
    private String id;
    private String name;
    private String type;
    private String value;
    // Add other fields from DscModelInnerParams if needed
}
