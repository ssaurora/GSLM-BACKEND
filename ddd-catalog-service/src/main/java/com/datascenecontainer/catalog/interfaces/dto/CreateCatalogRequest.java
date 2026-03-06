package com.datascenecontainer.catalog.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateCatalogRequest {
    @NotBlank(message = "parentCatalogId不能为空")
    private String parentCatalogId;

    @NotBlank(message = "catalogName不能为空")
    private String catalogName;

    @NotBlank(message = "userId不能为空")
    private String userId;

    private String taskId;

    public String getParentCatalogId() {
        return parentCatalogId;
    }

    public CreateCatalogRequest setParentCatalogId(String parentCatalogId) {
        this.parentCatalogId = parentCatalogId;
        return this;
    }

    public String getCatalogName() {
        return catalogName;
    }

    public CreateCatalogRequest setCatalogName(String catalogName) {
        this.catalogName = catalogName;
        return this;
    }

    public String getUserId() {
        return userId;
    }

    public CreateCatalogRequest setUserId(String userId) {
        this.userId = userId;
        return this;
    }

    public String getTaskId() {
        return taskId;
    }

    public CreateCatalogRequest setTaskId(String taskId) {
        this.taskId = taskId;
        return this;
    }
}
