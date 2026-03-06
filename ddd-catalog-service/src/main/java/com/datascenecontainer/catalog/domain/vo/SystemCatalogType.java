package com.datascenecontainer.catalog.domain.vo;

public enum SystemCatalogType {
    USER_ROOT("-1", "MyData"),
    SCENE_DATA_ROOT("-2", "SceneDataRoot"),
    WORKFLOW_MODEL("-3", "Workflow Model"),
    CUSTOM_MODEL("-4", "Custom Model");

    private final String parentSentinel;
    private final String defaultName;

    SystemCatalogType(String parentSentinel, String defaultName) {
        this.parentSentinel = parentSentinel;
        this.defaultName = defaultName;
    }

    public String parentSentinel() {
        return parentSentinel;
    }

    public String defaultName() {
        return defaultName;
    }
}
