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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/identity")
public class UserAccountController implements UserAccountService {
    private final RegistrationService registrationService;
    private final ActivationService activationService;
    private final LoginService loginService;
    private final PasswordResetService passwordResetService;

    public UserAccountController(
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
    @PostMapping("/users/register")
    public ApiResponse<RegisterResponse> register(@RequestBody RegisterRequest req) {
        try {
            RegistrationResult result = registrationService.register(req.getEmail(), req.getPassword());
            RegisterResponse resp = new RegisterResponse();
            resp.setUserId(result.userId);
            resp.setActivationCode(result.activationCode);
            return ApiResponse.ok(resp);
        } catch (ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @Override
    @GetMapping("/users/activate/{activationCode}")
    public ApiResponse<Void> activate(@PathVariable("activationCode") String activationCode) {
        try {
            activationService.activate(activationCode);
            return ApiResponse.ok(null);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @Override
    @PostMapping("/auth/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest req) {
        try {
            String token = loginService.login(req.getEmail(), req.getPassword());
            LoginResponse resp = new LoginResponse(token);
            return ApiResponse.ok(resp);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @Override
    @PostMapping("/users/resetPassword/sendCode")
    public ApiResponse<Void> sendResetCode(@RequestBody PasswordResetInitRequest req) {
        try {
            passwordResetService.sendCode(req.getEmail());
            return ApiResponse.ok(null);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @Override
    public ApiResponse<PasswordResetValidateResponse> validateResetCode(@RequestBody PasswordResetValidateRequest req) {
        try {
            String resetToken = passwordResetService.validateCode(req.getEmail(), req.getCode());
            PasswordResetValidateResponse resp = new PasswordResetValidateResponse(resetToken);
            return ApiResponse.ok(resp);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @Override
    @PostMapping("/users/resetPassword")
    public ApiResponse<Void> resetPassword(
            @RequestHeader("resetToken") String resetToken,
            @RequestBody PasswordResetConfirmRequest req
    ) {
        try {
            passwordResetService.resetPassword(resetToken, req.getEmail(), req.getNewPassword());
            return ApiResponse.ok(null);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }
}
