package com.datascenecontainer.identityaccount;

import com.datascenecontainer.identityaccount.domain.common.ForbiddenException;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;
import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.policy.ResetCodeExpiryPolicy;
import com.datascenecontainer.identityaccount.domain.user.vo.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Instant;

public class PasswordResetDomainTest {
    @Test
    public void resetCode_must_be_6_digits() {
        Assertions.assertThrows(ValidationException.class, () -> new ResetCode(null));
        Assertions.assertThrows(ValidationException.class, () -> new ResetCode("12345"));
        Assertions.assertThrows(ValidationException.class, () -> new ResetCode("1234567"));
        Assertions.assertThrows(ValidationException.class, () -> new ResetCode("12ab56"));
    }

    @Test
    public void verify_reset_code_expired() {
        UserAccount user = new UserAccount(
                UserId.newOne(),
                new EmailAddress("user@example.com"),
                new PasswordHash("hash"),
                ActivationCode.newOne()
        );
        user.activate(user.activationCode());
        ResetCodeExpiryPolicy policy = issuedAt -> issuedAt.plusSeconds(1);

        Instant issuedAt = Instant.parse("2026-01-01T00:00:00Z");
        user.startReset(new ResetCode("123456"), issuedAt, policy);

        Assertions.assertThrows(
                ForbiddenException.class,
                () -> user.verifyResetCode(new ResetCode("123456"), issuedAt.plusSeconds(2))
        );
    }
}
