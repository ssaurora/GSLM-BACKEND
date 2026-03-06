package com.datascenecontainer.identityaccount.interfaces;

import com.datascenecontainer.identityaccount.application.ActivationService;
import com.datascenecontainer.identityaccount.application.LoginService;
import com.datascenecontainer.identityaccount.application.PasswordResetService;
import com.datascenecontainer.identityaccount.application.RegistrationResult;
import com.datascenecontainer.identityaccount.application.RegistrationService;
import com.datascenecontainer.identityaccount.domain.common.ForbiddenException;
import com.datascenecontainer.identityaccount.domain.common.NotFoundException;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;
import com.datascenecontainer.identityaccount.interfaces.dto.*;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

/**
 * Dubbo Service Implementation
 * <p>
 * Exposes UserAccountService as a Dubbo RPC service.
 * Note: Exceptions are caught and wrapped in ApiResponse to be consistent with the contract.
 * In a pure RPC environment, we might prefer throwing exceptions directly, but here we follow the ApiResponse contract.
 */
@DubboService(version = "1.0.0")
@Component
public class UserAccountDubboServiceImpl implements UserAccountService {

    private final RegistrationService registrationService;
    private final ActivationService activationService;
    private final LoginService loginService;
    private final PasswordResetService passwordResetService;

    public UserAccountDubboServiceImpl(
            RegistrationService registrationService,
            ActivationService activationService,
            LoginService loginService,
            PasswordResetService passwordResetService
    ) {
        this.registrationService = registrationService;
        this.activationService = activationService;
        this.loginService = loginService;
        this.passwordResetService = passwordResetService;
    }

    @Override
    public ApiResponse<RegisterResponse> register(RegisterRequest req) {
        try {
            RegistrationResult result = registrationService.register(req.getEmail(), req.getPassword());
            RegisterResponse resp = new RegisterResponse();
            resp.setUserId(result.userId);
            resp.setActivationCode(result.activationCode);
            return ApiResponse.ok(resp);
        } catch (ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<Void> activate(String activationCode) {
        try {
            activationService.activate(activationCode);
            return ApiResponse.ok(null);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<LoginResponse> login(LoginRequest req) {
        try {
            String token = loginService.login(req.getEmail(), req.getPassword());
            LoginResponse resp = new LoginResponse(token);
            return ApiResponse.ok(resp);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<Void> sendResetCode(PasswordResetInitRequest req) {
        try {
            passwordResetService.sendCode(req.getEmail());
            return ApiResponse.ok(null);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<PasswordResetValidateResponse> validateResetCode(PasswordResetValidateRequest req) {
        try {
            String resetToken = passwordResetService.validateCode(req.getEmail(), req.getCode());
            PasswordResetValidateResponse resp = new PasswordResetValidateResponse(resetToken);
            return ApiResponse.ok(resp);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<Void> resetPassword(String resetToken, PasswordResetConfirmRequest req) {
        try {
            // Note: In RPC context, resetToken might be passed in headers or arguments.
            // Here we prioritize the argument if available, but the interface definition has it as separate arg.
            passwordResetService.resetPassword(resetToken, req.getEmail(), req.getNewPassword());
            return ApiResponse.ok(null);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }
}
