package com.datascenecontainer.identityaccount.domain.user.vo;

import com.datascenecontainer.identityaccount.domain.common.ValidationException;

import java.util.Objects;

public class ResetToken {
    private final String value;

    public ResetToken(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("resetToken不能为空");
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResetToken resetToken = (ResetToken) o;
        return Objects.equals(value, resetToken.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
