package com.datascenecontainer.identityaccount.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(description = "验证重置码请求")
public class PasswordResetValidateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱", required = true)
    private String email;

    @Schema(description = "重置码", required = true)
    private String code;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
