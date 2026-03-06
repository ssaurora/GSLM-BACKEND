package com.datascenecontainer.identityaccount.infrastructure.time;

import com.datascenecontainer.identityaccount.domain.user.policy.ResetCodeExpiryPolicy;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class TenMinutesResetCodeExpiryPolicy implements ResetCodeExpiryPolicy {
    @Override
    public Instant expiresAt(Instant issuedAt) {
        return issuedAt.plus(10, ChronoUnit.MINUTES);
    }
}
