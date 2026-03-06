package com.datascenecontainer.identityaccount.domain.user.policy;

import java.time.Instant;

public interface ResetCodeExpiryPolicy {
    Instant expiresAt(Instant issuedAt);
}
