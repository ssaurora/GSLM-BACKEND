package com.datascenecontainer.catalog.domain.model;

import com.datascenecontainer.catalog.domain.common.ValidationException;
import com.datascenecontainer.catalog.domain.vo.CatalogId;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.NodeType;
import com.datascenecontainer.catalog.domain.vo.UserId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Catalog {
    private final CatalogId id;
    private final UserId userId;
    private final CatalogName name;
    private final CatalogId parentId;
    private final int level;
    private final String taskId;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<CatalogNodeRef> children;

    private Catalog(CatalogId id,
                    UserId userId,
                    CatalogName name,
                    CatalogId parentId,
                    int level,
                    String taskId,
                    Instant createdAt,
                    Instant updatedAt,
                    List<CatalogNodeRef> children) {
        if (id == null) throw new ValidationException("CatalogId不能为空");
        if (userId == null) throw new ValidationException("UserId不能为空");
        if (name == null) throw new ValidationException("目录名称不能为空");
        if (parentId == null) throw new ValidationException("ParentCatalogId不能为空");
        if (level < 0) throw new ValidationException("目录层级非法");
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.parentId = parentId;
        this.level = level;
        this.taskId = taskId;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
        this.children = children == null ? new ArrayList<>() : new ArrayList<>(children);
    }

    public static Catalog create(CatalogId id,
                                 UserId userId,
                                 CatalogName name,
                                 CatalogId parentId,
                                 int level,
                                 String taskId,
                                 Instant now) {
        Instant t = now == null ? Instant.now() : now;
        return new Catalog(id, userId, name, parentId, level, taskId, t, t, Collections.emptyList());
    }

    public static Catalog reconstitute(CatalogId id,
                                       UserId userId,
                                       CatalogName name,
                                       CatalogId parentId,
                                       int level,
                                       String taskId,
                                       Instant createdAt,
                                       Instant updatedAt,
                                       List<CatalogNodeRef> children) {
        return new Catalog(id, userId, name, parentId, level, taskId, createdAt, updatedAt, children);
    }

    public CatalogId id() {
        return id;
    }

    public String getId() {
        return id.value();
    }

    public UserId userId() {
        return userId;
    }

    public String getUserId() {
        return userId.value();
    }

    public CatalogName name() {
        return name;
    }

    public String getName() {
        return name.value();
    }

    public CatalogId parentId() {
        return parentId;
    }

    public String getParentId() {
        return parentId.value();
    }

    public int level() {
        return level;
    }

    public int getLevel() {
        return level;
    }

    public String taskId() {
        return taskId;
    }

    public String getTaskId() {
        return taskId;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long total() {
        return children.size();
    }

    public long getTotal() {
        return total();
    }

    public List<CatalogNodeRef> children() {
        return Collections.unmodifiableList(children);
    }

    public List<CatalogNodeRef> getChildren() {
        return children();
    }

    public void addChild(CatalogNodeRef child, Instant now) {
        if (child == null) {
            throw new ValidationException("子节点不能为空");
        }
        if (child.type() == NodeType.FOLDER) {
            for (CatalogNodeRef it : children) {
                if (it.type() == NodeType.FOLDER && it.name().equals(child.name())) {
                    throw new ValidationException("创建目录失败！存在同名目录，请确保同级目录名唯一！");
                }
            }
        }
        children.add(child);
        updatedAt = now == null ? Instant.now() : now;
    }

    public void removeChildById(String childId, Instant now) {
        if (childId == null || childId.trim().isEmpty()) {
            throw new ValidationException("子节点ID不能为空");
        }
        String target = childId.trim();
        children.removeIf(it -> Objects.equals(it.id(), target));
        updatedAt = now == null ? Instant.now() : now;
    }
}
