package com.datascenecontainer.identityaccount.domain.user.vo;

import com.datascenecontainer.identityaccount.domain.common.Identifier;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;

import java.util.Objects;
import java.util.UUID;

public class ActivationCode implements Identifier {
    private final String value;

    public ActivationCode(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("activationCode不能为空");
        }
        this.value = value.trim();
    }

    public static ActivationCode newOne() {
        return new ActivationCode(UUID.randomUUID().toString().replace("-", ""));
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ActivationCode that = (ActivationCode) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
