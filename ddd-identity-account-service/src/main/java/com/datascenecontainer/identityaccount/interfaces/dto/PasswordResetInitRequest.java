package com.datascenecontainer.identityaccount.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(description = "密码重置申请请求")
public class PasswordResetInitRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱", required = true)
    private String email;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
