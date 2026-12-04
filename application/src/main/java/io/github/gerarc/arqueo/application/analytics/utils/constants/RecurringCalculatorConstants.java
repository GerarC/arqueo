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

    /** Fewest occurrences that make a movement recurring on their regularity alone. */
    public static final int MIN_OCCURRENCES = 3;

    /** A gap between two occurrences may differ this many percent from a whole multiple of the usual gap. */
    public static final int REGULARITY_TOLERANCE_PERCENT = 20;

    /** At least this percent of the gaps must keep the rhythm; an extra or an adjusted payment may break the others. */
    public static final int MIN_CONFORMING_PERCENT = 75;

    /** The most occurrences that may be missing in a row (a statement that is not imported) in the same cadence. */
    public static final int MAX_GAP_MULTIPLE = 3;

    /** The cadences (days) that make a movement with only two occurrences recurring: weekly, fortnightly, monthly, yearly. */
    public static final int[] STANDARD_CADENCES = {7, 14, 30, 365};

    /** How far (percent, never under MIN_STANDARD_SLACK_DAYS days) a single gap may be from a standard cadence. */
    public static final int STANDARD_TOLERANCE_PERCENT = 10;

    public static final int MIN_STANDARD_SLACK_DAYS = 2;
}
