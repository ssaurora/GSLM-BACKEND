package com.datascenecontainer.asset.domain.vo;

import com.datascenecontainer.asset.domain.common.ValidationException;

import java.io.Serializable;
import java.util.Objects;

public final class AssetId implements Serializable {
    private final String value;

    public AssetId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("AssetId不能为空");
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
        AssetId assetId = (AssetId) o;
        return Objects.equals(value, assetId.value);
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
