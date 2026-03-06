package com.datascenecontainer.catalog.domain.vo;

import com.datascenecontainer.catalog.domain.common.ValidationException;

import java.io.Serializable;
import java.util.Objects;

public final class CatalogId implements Serializable {
    private final String value;

    public CatalogId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("CatalogId不能为空");
        }
        this.value = value.trim();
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
        CatalogId catalogId = (CatalogId) o;
        return Objects.equals(value, catalogId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
