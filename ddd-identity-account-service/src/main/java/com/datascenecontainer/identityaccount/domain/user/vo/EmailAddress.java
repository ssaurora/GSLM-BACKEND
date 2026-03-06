package com.datascenecontainer.identityaccount.domain.user.vo;

import com.datascenecontainer.identityaccount.domain.common.Identifier;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;

import java.util.Locale;
import java.util.Objects;

public class EmailAddress implements Identifier {
    private final String value;

    public EmailAddress(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("email不能为空");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("email格式错误");
        }
        this.value = normalized;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmailAddress that = (EmailAddress) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
