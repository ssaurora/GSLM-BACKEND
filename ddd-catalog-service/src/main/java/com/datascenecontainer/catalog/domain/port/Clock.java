package com.datascenecontainer.catalog.domain.port;

import java.time.Instant;

public interface Clock {
    Instant now();
}
