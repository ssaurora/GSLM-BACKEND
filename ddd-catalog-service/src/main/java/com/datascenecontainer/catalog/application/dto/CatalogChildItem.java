package com.datascenecontainer.catalog.application.dto;

import java.io.Serializable;
import java.time.Instant;

public class CatalogChildItem implements Serializable {
    private String id;
    private String name;
    private String type;
    private Instant updatedAt;
    private Long size;

    public String getId() {
        return id;
    }

    public CatalogChildItem setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public CatalogChildItem setName(String name) {
        this.name = name;
        return this;
    }

    public String getType() {
        return type;
    }

    public CatalogChildItem setType(String type) {
        this.type = type;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public CatalogChildItem setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Long getSize() {
        return size;
    }

    public CatalogChildItem setSize(Long size) {
        this.size = size;
        return this;
    }
}
