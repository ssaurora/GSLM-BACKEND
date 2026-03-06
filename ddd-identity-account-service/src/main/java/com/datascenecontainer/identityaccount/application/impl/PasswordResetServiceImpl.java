package com.datascenecontainer.identityaccount.application.impl;

import com.datascenecontainer.identityaccount.application.PasswordResetService;
import com.datascenecontainer.identityaccount.domain.common.NotFoundException;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;
import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.policy.ResetCodeExpiryPolicy;
import com.datascenecontainer.identityaccount.domain.user.port.*;
import com.datascenecontainer.identityaccount.domain.user.vo.*;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {
    private final UserAccountRepository userRepository;
    private final PasswordHashingService passwordHashingService;
    private final ResetTokenService resetTokenService;
    private final Clock clock;
    private final ResetCodeService resetCodeService;
    private final ResetCodeExpiryPolicy resetCodeExpiryPolicy;

    public PasswordResetServiceImpl(
            UserAccountRepository userRepository,
            PasswordHashingService passwordHashingService,
            ResetTokenService resetTokenService,
            Clock clock,
            ResetCodeService resetCodeService,
            ResetCodeExpiryPolicy resetCodeExpiryPolicy
    ) {
        this.userRepository = userRepository;
        this.passwordHashingService = passwordHashingService;
        this.resetTokenService = resetTokenService;
        this.clock = clock;
        this.resetCodeService = resetCodeService;
        this.resetCodeExpiryPolicy = resetCodeExpiryPolicy;
    }

    @Override
    public void sendCode(String email) {
        EmailAddress emailAddress = new EmailAddress(email);
        UserAccount user = userRepository.find(emailAddress);
        if (user == null) {
            throw new NotFoundException("账号不存在");
        }
        ResetCode resetCode = resetCodeService.issue();
        user.startReset(resetCode, clock.now(), resetCodeExpiryPolicy);
        userRepository.save(user);
    }

    @Override
    public String validateCode(String email, String code) {
        EmailAddress emailAddress = new EmailAddress(email);
        UserAccount user = userRepository.find(emailAddress);
        if (user == null) {
            throw new NotFoundException("账号不存在");
        }
        ResetCode resetCode = new ResetCode(code);
        user.verifyResetCode(resetCode, clock.now());
        userRepository.save(user);
        return resetTokenService.issue(user.id()).value();
    }

    @Override
    public void resetPassword(String resetToken, String email, String newPassword) {
        if (resetToken == null || resetToken.trim().isEmpty()) {
            throw new ValidationException("resetToken不能为空");
        }
        ResetToken token = new ResetToken(resetToken);
        UserId userId = resetTokenService.verify(token);
        if (userId == null) {
            throw new ValidationException("resetToken无效");
        }

        EmailAddress emailAddress = new EmailAddress(email);
        UserAccount user = userRepository.find(userId);
        if (user == null || !user.email().equals(emailAddress)) {
            throw new NotFoundException("账号不存在");
        }

        PasswordHash hash = passwordHashingService.hash(new PlainPassword(newPassword));
        user.changePassword(hash);
        userRepository.save(user);
    }
}
