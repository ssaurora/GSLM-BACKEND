package com.datascenecontainer.identityaccount.domain.user.port;

import java.time.Instant;

public interface Clock {
    Instant now();
}
