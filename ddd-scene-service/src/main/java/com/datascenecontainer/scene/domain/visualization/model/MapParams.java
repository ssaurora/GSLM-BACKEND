package com.datascenecontainer.scene.domain.visualization.model;

import lombok.Data;
import java.util.List;

@Data
public class MapParams {
    private List<Double> center;
    private Double zoom;
}
