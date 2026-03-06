package com.datascenecontainer.identityaccount.infrastructure.time;

import com.datascenecontainer.identityaccount.domain.user.port.Clock;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SystemClock implements Clock {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
