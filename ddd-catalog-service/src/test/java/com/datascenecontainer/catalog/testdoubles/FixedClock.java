package com.datascenecontainer.catalog.testdoubles;

import com.datascenecontainer.catalog.domain.port.Clock;

import java.time.Instant;

public class FixedClock implements Clock {
    private Instant now;

    public FixedClock(Instant now) {
        this.now = now;
    }

    @Override
    public Instant now() {
        return now;
    }

    public void setNow(Instant now) {
        this.now = now;
    }
}

