package com.datascenecontainer.catalog.infrastructure.time;

import com.datascenecontainer.catalog.domain.port.Clock;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SystemClock implements Clock {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
