package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;

import java.time.Duration;
import java.util.function.LongSupplier;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.DEADLINE_CHECK_INTERVAL;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.TIMEOUT;

/**
 * The time a query may take. It is cooperative: the engine asks {@link #check()} while it works (every few hundred
 * rows) and the query stops with {@code data.timeout} once the time is up. It cannot interrupt a read of the database
 * or a sort that is already running; those are checked before and after.
 */
public final class QueryDeadline {

    private static final QueryDeadline NONE = new QueryDeadline(Long.MAX_VALUE, System::nanoTime);

    private final long limit;
    private final LongSupplier nanos;
    private int counter;

    private QueryDeadline(long limit, LongSupplier nanos) {
        this.limit = limit;
        this.nanos = nanos;
    }

    /** No limit. */
    public static QueryDeadline none() {
        return NONE;
    }

    /** A deadline this long from now, read from the given clock (nanoseconds). */
    public static QueryDeadline after(Duration time, LongSupplier nanos) {
        return new QueryDeadline(nanos.getAsLong() + time.toNanos(), nanos);
    }

    /** Called once per row: it looks at the clock every few hundred calls. */
    public void tick() {
        if (limit != Long.MAX_VALUE && ++counter % DEADLINE_CHECK_INTERVAL == 0) {
            check();
        }
    }

    /** Looks at the clock now. */
    public void check() {
        if (limit != Long.MAX_VALUE && nanos.getAsLong() - limit > 0) {
            throw new DataQueryException(TIMEOUT, "query");
        }
    }
}
