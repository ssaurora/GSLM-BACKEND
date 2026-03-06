package com.datascenecontainer.scene.domain.visualization.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.List;

@Data
public class SceneSource {
    private String sourceId;
    private String sourceName;
    private String sourceType;
    private String url;
    private String user;
    private String geoType;
    private String fileType;
    private String ptName;
    private List<Double> bbox;
    private JSONObject clusterOptions;
}
