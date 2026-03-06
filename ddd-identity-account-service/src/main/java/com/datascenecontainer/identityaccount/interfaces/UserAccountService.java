package com.datascenecontainer.identityaccount.interfaces;

import com.datascenecontainer.identityaccount.interfaces.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 用户账户服务 API 契约
 * <p>
 * 定义了用户账户相关的微服务接口标准。
 */
@Tag(name = "UserAccountService", description = "用户账户服务 - 提供用户注册、激活、密码重置等功能")
public interface UserAccountService {

    @Operation(summary = "用户注册", description = "创建新用户并返回激活码")
    ApiResponse<RegisterResponse> register(@Parameter(description = "注册请求", required = true) RegisterRequest request);

    @Operation(summary = "用户激活", description = "验证激活码并激活用户账户")
    ApiResponse<Void> activate(@Parameter(description = "激活码", required = true) String activationCode);

    @Operation(summary = "用户登录", description = "验证用户凭据并返回会话令牌")
    ApiResponse<LoginResponse> login(@Parameter(description = "登录请求", required = true) LoginRequest request);

    @Operation(summary = "密码重置申请", description = "发起密码重置请求并发送重置码")
    ApiResponse<Void> sendResetCode(@Parameter(description = "密码重置申请请求", required = true) PasswordResetInitRequest request);

    @Operation(summary = "验证密码重置码", description = "验证重置码并返回重置令牌")
    ApiResponse<PasswordResetValidateResponse> validateResetCode(@Parameter(description = "验证重置码请求", required = true) PasswordResetValidateRequest request);

    @Operation(summary = "确认密码重置", description = "使用重置令牌设置新密码")
    ApiResponse<Void> resetPassword(
            @Parameter(description = "重置令牌", required = true) String resetToken,
            @Parameter(description = "密码重置确认请求", required = true) PasswordResetConfirmRequest request
    );
}
