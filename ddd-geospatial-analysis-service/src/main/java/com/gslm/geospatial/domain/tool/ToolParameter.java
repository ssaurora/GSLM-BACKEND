package com.gslm.geospatial.domain.tool;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Value Object representing a tool parameter definition
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToolParameter {

    private String paramId;
    private String name;
    private String type; // e.g., "String", "Double", "File"
    private String category; // e.g., "Data", "Value"
    private String identifier; // Command line flag or key
    private String description;
    private Boolean isOptional;

    // We can use a Map or specific object for constraints if needed.
    // For now, keeping it generic object or specific if we knew the structure.
    // Based on legacy: DscGeoAnalysisToolParamConstraints
    private ParameterConstraints constraints;
    
    // Based on legacy: DscGeoAnalysisToolParamRelyOn
    private ParameterDependency relyOn;

}
