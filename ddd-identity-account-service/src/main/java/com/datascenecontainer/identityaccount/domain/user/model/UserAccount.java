package com.datascenecontainer.identityaccount.domain.user.model;

import com.datascenecontainer.identityaccount.domain.common.AggregateRoot;
import com.datascenecontainer.identityaccount.domain.common.ForbiddenException;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;
import com.datascenecontainer.identityaccount.domain.user.policy.ResetCodeExpiryPolicy;
import com.datascenecontainer.identityaccount.domain.user.port.PasswordHashingService;
import com.datascenecontainer.identityaccount.domain.user.vo.*;

import java.time.Instant;

public class UserAccount implements AggregateRoot<UserId> {
    private UserId userId;
    private EmailAddress email;
    private PasswordHash passwordHash;
    private AccountStatus status;
    private ActivationCode activationCode;
    private ResetCode resetCode;
    private Instant resetCodeExpiresAt;

    public UserAccount(UserId userId, EmailAddress email, PasswordHash passwordHash, ActivationCode activationCode) {
        if (userId == null) throw new ValidationException("userId不能为空");
        if (email == null) throw new ValidationException("email不能为空");
        if (passwordHash == null) throw new ValidationException("passwordHash不能为空");
        if (activationCode == null) throw new ValidationException("activationCode不能为空");
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.activationCode = activationCode;
        this.status = AccountStatus.PENDING_ACTIVATION;
    }

    @Override
    public UserId id() {
        return userId;
    }

    public EmailAddress email() {
        return email;
    }

    public ActivationCode activationCode() {
        return activationCode;
    }

    public AccountStatus status() {
        return status;
    }

    public void ensureActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new ForbiddenException("账号未激活");
        }
    }

    public void verifyPassword(PlainPassword plainPassword, PasswordHashingService passwordHashingService) {
        if (plainPassword == null) throw new ValidationException("password不能为空");
        if (passwordHashingService == null) throw new ValidationException("passwordHashingService不能为空");
        if (!passwordHashingService.verify(plainPassword, this.passwordHash)) {
            throw new ForbiddenException("密码错误");
        }
    }

    public void activate(ActivationCode code) {
        if (status != AccountStatus.PENDING_ACTIVATION) {
            return;
        }
        if (code == null || !code.equals(this.activationCode)) {
            throw new ForbiddenException("激活码无效");
        }
        this.status = AccountStatus.ACTIVE;
        this.activationCode = null;
    }

    public void changePassword(PasswordHash newHash) {
        ensureActive();
        if (newHash == null) throw new ValidationException("passwordHash不能为空");
        this.passwordHash = newHash;
        this.resetCode = null;
        this.resetCodeExpiresAt = null;
    }

    public void startReset(ResetCode code, Instant now, ResetCodeExpiryPolicy expiryPolicy) {
        ensureActive();
        if (code == null) throw new ValidationException("resetCode不能为空");
        if (now == null) throw new ValidationException("now不能为空");
        if (expiryPolicy == null) throw new ValidationException("expiryPolicy不能为空");
        this.resetCode = code;
        this.resetCodeExpiresAt = expiryPolicy.expiresAt(now);
    }

    public void verifyResetCode(ResetCode code, Instant now) {
        if (code == null) throw new ValidationException("resetCode不能为空");
        if (now == null) throw new ValidationException("now不能为空");
        if (resetCode == null || resetCodeExpiresAt == null) {
            throw new ForbiddenException("未发起重置流程");
        }
        if (now.isAfter(resetCodeExpiresAt)) {
            throw new ForbiddenException("验证码已过期");
        }
        if (!code.equals(resetCode)) {
            throw new ForbiddenException("验证码错误");
        }
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }

    public Instant resetCodeExpiresAt() {
        return resetCodeExpiresAt;
    }

    public ResetCode resetCode() {
        return resetCode;
    }

    private UserAccount(
            UserId userId,
            EmailAddress email,
            PasswordHash passwordHash,
            AccountStatus status,
            ActivationCode activationCode,
            ResetCode resetCode,
            Instant resetCodeExpiresAt
    ) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.status = status;
        this.activationCode = activationCode;
        this.resetCode = resetCode;
        this.resetCodeExpiresAt = resetCodeExpiresAt;
    }

    public static UserAccount reconstitute(
            UserId userId,
            EmailAddress email,
            PasswordHash passwordHash,
            AccountStatus status,
            ActivationCode activationCode,
            ResetCode resetCode,
            Instant resetCodeExpiresAt
    ) {
        return new UserAccount(userId, email, passwordHash, status, activationCode, resetCode, resetCodeExpiresAt);
    }
}
