package com.datascenecontainer.catalog.application.dto;

import java.io.Serializable;
import java.util.List;

public class CatalogTreeNode implements Serializable {
    private String id;
    private String label;
    private String catalogId;
    private String type;
    private List<CatalogTreeNode> children;

    public String getId() {
        return id;
    }

    public CatalogTreeNode setId(String id) {
        this.id = id;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public CatalogTreeNode setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getCatalogId() {
        return catalogId;
    }

    public CatalogTreeNode setCatalogId(String catalogId) {
        this.catalogId = catalogId;
        return this;
    }

    public String getType() {
        return type;
    }

    public CatalogTreeNode setType(String type) {
        this.type = type;
        return this;
    }

    public List<CatalogTreeNode> getChildren() {
        return children;
    }

    public CatalogTreeNode setChildren(List<CatalogTreeNode> children) {
        this.children = children;
        return this;
    }
}
