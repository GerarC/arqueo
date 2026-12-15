package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.model.ComparisonMode;

import java.time.temporal.ChronoUnit;

/** The earlier range a chosen range is compared with. Pure. */
public final class PreviousRange {

    private PreviousRange() {
    }

    public static DateRange of(DateRange range, ComparisonMode mode) {
        return switch (mode) {
            case SAME_PERIOD_LAST_YEAR -> new DateRange(range.from().minusYears(1), range.to().minusYears(1));
            case PREVIOUS_PERIOD -> {
                long days = ChronoUnit.DAYS.between(range.from(), range.to()) + 1;
                yield new DateRange(range.from().minusDays(days), range.from().minusDays(1));
            }
        };
    }
}
