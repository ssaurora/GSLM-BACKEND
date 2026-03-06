package com.datascenecontainer.identityaccount.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(description = "注册请求")
public class RegisterRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱地址", example = "user@example.com", required = true)
    private String email;

    @Schema(description = "密码", example = "StrongPass123!", required = true)
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
