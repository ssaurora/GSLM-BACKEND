package com.gslm.geospatial.domain.tool;

import lombok.Data;

@Data
public class ParameterConstraints {
    // Assuming structure based on name
    private Object min;
    private Object max;
    private Object options; // Enum values
    // Add other fields as necessary from DscGeoAnalysisToolParamConstraints
}
