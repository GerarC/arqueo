package io.github.gerarc.arqueo.domain.shared.spi;

import java.time.Instant;

/** Source of the current time, so use cases stay deterministic under test. */
public interface ClockPort {

    /** The current instant. */
    Instant now();

    /** A clock backed by the system clock. */
    static ClockPort system() {
        return Instant::now;
    }
}
