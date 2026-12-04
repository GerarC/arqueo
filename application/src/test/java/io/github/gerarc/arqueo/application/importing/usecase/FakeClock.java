package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.time.Instant;

/** A clock that always says the same instant. */
final class FakeClock implements ClockPort {

    private final Instant now;

    FakeClock(Instant now) {
        this.now = now;
    }

    @Override
    public Instant now() {
        return now;
    }
}
