package com.datascenecontainer.identityaccount.domain.user.vo;

import com.datascenecontainer.identityaccount.domain.common.ValidationException;

public class PlainPassword {
    private final String value;

    public PlainPassword(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("password不能为空");
        }
        if (value.length() < 8) {
            throw new ValidationException("password长度至少8位");
        }
        this.value = value;
    }

    public String value() {
        return value;
    }
}
