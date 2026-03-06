package com.datascenecontainer.catalog.domain.model;

import com.datascenecontainer.catalog.domain.common.ValidationException;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.NodeType;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public final class CatalogNodeRef implements Serializable {
    private final String id;
    private final CatalogName name;
    private final NodeType type;
    private final Instant updatedAt;
    private final Long size;

    public CatalogNodeRef(String id, CatalogName name, NodeType type, Instant updatedAt, Long size) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("子节点ID不能为空");
        }
        if (name == null) {
            throw new ValidationException("子节点名称不能为空");
        }
        if (type == null) {
            throw new ValidationException("子节点类型不能为空");
        }
        this.id = id.trim();
        this.name = name;
        this.type = type;
        this.updatedAt = updatedAt == null ? Instant.now() : updatedAt;
        this.size = size;
    }

    public String id() {
        return id;
    }

    public String getId() {
        return id;
    }

    public CatalogName name() {
        return name;
    }

    public String getName() {
        return name.value();
    }

    public NodeType type() {
        return type;
    }

    public String getType() {
        return type.toLegacyType();
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long size() {
        return size;
    }

    public Long getSize() {
        return size;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CatalogNodeRef that = (CatalogNodeRef) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
