package com.datascenecontainer.catalog.application.dto;

import java.io.Serializable;

public class BreadcrumbItem implements Serializable {
    private String catalogId;
    private String label;

    public BreadcrumbItem() {
    }

    public BreadcrumbItem(String catalogId, String label) {
        this.catalogId = catalogId;
        this.label = label;
    }

    public String getCatalogId() {
        return catalogId;
    }

    public BreadcrumbItem setCatalogId(String catalogId) {
        this.catalogId = catalogId;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public BreadcrumbItem setLabel(String label) {
        this.label = label;
        return this;
    }
}
