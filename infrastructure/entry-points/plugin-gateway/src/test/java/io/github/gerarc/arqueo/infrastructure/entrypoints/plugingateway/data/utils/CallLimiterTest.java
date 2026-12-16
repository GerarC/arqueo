package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.utils;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

class CallLimiterTest {

    @Test
    void callsOverTheLimitAreRefusedUntilTheMinuteHasPassed() {
        AtomicLong now = new AtomicLong(1_000);
        CallLimiter limiter = new CallLimiter(2, now::get);

        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isFalse();

        now.addAndGet(60_000);

        assertThat(limiter.tryAcquire()).isTrue();
    }
}
