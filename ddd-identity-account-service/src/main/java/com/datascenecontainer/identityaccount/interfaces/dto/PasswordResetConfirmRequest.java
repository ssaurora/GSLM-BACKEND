package com.datascenecontainer.identityaccount.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(description = "密码重置确认请求")
public class PasswordResetConfirmRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱", required = true)
    private String email;

    @Schema(description = "重置令牌", required = true)
    private String resetToken;

    @Schema(description = "新密码", required = true)
    private String newPassword;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
