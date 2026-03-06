package com.datascenecontainer.identityaccount.domain.user.vo;

import com.datascenecontainer.identityaccount.domain.common.ValidationException;

import java.util.Objects;

public class ResetCode {
    private final String value;

    public ResetCode(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("resetCode不能为空");
        }
        String normalized = value.trim();
        if (!normalized.matches("^\\d{6}$")) {
            throw new ValidationException("resetCode必须是6位数字");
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
        ResetCode resetCode = (ResetCode) o;
        return Objects.equals(value, resetCode.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
