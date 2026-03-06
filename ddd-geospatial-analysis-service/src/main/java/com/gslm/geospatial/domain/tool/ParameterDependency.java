package com.gslm.geospatial.domain.tool;

import lombok.Data;

@Data
public class ParameterDependency {
    private String targetParamId;
    private String value;
    // Add other fields as necessary from DscGeoAnalysisToolParamRelyOn
}
