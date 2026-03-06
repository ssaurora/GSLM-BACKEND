package com.datascenecontainer.catalog.application.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

public class CatalogDetail implements Serializable {
    private String id;
    private String userId;
    private String name;
    private long total;
    private int level;
    private String parent;
    private List<CatalogChildItem> children;
    private Instant createdAt;
    private Instant updatedAt;
    private String taskId;

    public String getId() {
        return id;
    }

    public CatalogDetail setId(String id) {
        this.id = id;
        return this;
    }

    public String getUserId() {
        return userId;
    }

    public CatalogDetail setUserId(String userId) {
        this.userId = userId;
        return this;
    }

    public String getName() {
        return name;
    }

    public CatalogDetail setName(String name) {
        this.name = name;
        return this;
    }

    public long getTotal() {
        return total;
    }

    public CatalogDetail setTotal(long total) {
        this.total = total;
        return this;
    }

    public int getLevel() {
        return level;
    }

    public CatalogDetail setLevel(int level) {
        this.level = level;
        return this;
    }

    public String getParent() {
        return parent;
    }

    public CatalogDetail setParent(String parent) {
        this.parent = parent;
        return this;
    }

    public List<CatalogChildItem> getChildren() {
        return children;
    }

    public CatalogDetail setChildren(List<CatalogChildItem> children) {
        this.children = children;
        return this;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public CatalogDetail setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public CatalogDetail setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public String getTaskId() {
        return taskId;
    }

    public CatalogDetail setTaskId(String taskId) {
        this.taskId = taskId;
        return this;
    }
}
