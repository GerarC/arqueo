package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.utils;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.LongSupplier;

/** Lets through at most a number of calls in a sliding minute. One instance per plugin, shared by all its ports. */
public final class CallLimiter {

    private static final long WINDOW_MILLIS = 60_000;

    private final int maxPerMinute;
    private final LongSupplier clock;
    private final Deque<Long> calls = new ArrayDeque<>();

    public CallLimiter(int maxPerMinute) {
        this(maxPerMinute, System::currentTimeMillis);
    }

    public CallLimiter(int maxPerMinute, LongSupplier clock) {
        this.maxPerMinute = maxPerMinute;
        this.clock = clock;
    }

    /** Whether this call may go ahead; it is counted when it does. */
    public synchronized boolean tryAcquire() {
        long now = clock.getAsLong();
        while (!calls.isEmpty() && now - calls.peekFirst() >= WINDOW_MILLIS) {
            calls.pollFirst();
        }
        if (calls.size() >= maxPerMinute) {
            return false;
        }
        calls.addLast(now);
        return true;
    }
}
