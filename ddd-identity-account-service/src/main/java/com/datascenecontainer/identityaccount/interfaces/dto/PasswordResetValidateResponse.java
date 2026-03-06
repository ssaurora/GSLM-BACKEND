package com.datascenecontainer.identityaccount.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(description = "验证重置码响应")
public class PasswordResetValidateResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "重置令牌 (用于最终重置密码)")
    private String resetToken;

    public PasswordResetValidateResponse(String resetToken) {
        this.resetToken = resetToken;
    }

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }
}
