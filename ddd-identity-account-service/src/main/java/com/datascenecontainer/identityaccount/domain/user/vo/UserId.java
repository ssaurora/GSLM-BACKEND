package com.datascenecontainer.identityaccount.domain.user.vo;

import com.datascenecontainer.identityaccount.domain.common.Identifier;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;

import java.util.Objects;
import java.util.UUID;

public class UserId implements Identifier {
    private final String value;

    public UserId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("userId不能为空");
        }
        this.value = value.trim();
    }

    public static UserId newOne() {
        return new UserId(UUID.randomUUID().toString());
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserId userId = (UserId) o;
        return Objects.equals(value, userId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
