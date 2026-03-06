package com.datascenecontainer.asset.domain.vo;

import com.datascenecontainer.asset.domain.common.ValidationException;

import java.io.Serializable;
import java.util.Objects;

public final class Tag implements Serializable {
    private final TagType type;
    private final String value;

    public Tag(TagType type, String value) {
        if (type == null) {
            throw new ValidationException("TagType不能为空");
        }
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("Tag值不能为空");
        }
        this.type = type;
        this.value = value.trim();
    }

    public TagType type() {
        return type;
    }

    public TagType getType() {
        return type;
    }

    public String value() {
        return value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return type == tag.type && Objects.equals(value, tag.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, value);
    }
}
