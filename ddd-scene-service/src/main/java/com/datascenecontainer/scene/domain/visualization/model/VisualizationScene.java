package com.datascenecontainer.scene.domain.visualization.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class VisualizationScene {
    private String id; // Matches SceneRegistry ID
    private List<SceneSource> sources;
    private List<JSONObject> layers;
    private JSONObject pos;
    private MapParams mapParams;
}
