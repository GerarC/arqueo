package io.github.gerarc.arqueo.application.analytics.utils.constants;

import io.github.gerarc.arqueo.application.analytics.utils.RecurringCalculator;

/** Constants of {@link RecurringCalculator}. */
public final class RecurringCalculatorConstants {

    private RecurringCalculatorConstants() {
    }

    /** How many days after the last movement the projection covers. */
    public static final int PROJECTION_DAYS = 90;

    /** Movements that come back more often than this many days are not projected (too noisy). */
    public static final int MIN_CADENCE_DAYS = 5;

    /** Movements that come back less often than this many days are not projected (too rare to trust). */
    public static final int MAX_CADENCE_DAYS = 65;
}
