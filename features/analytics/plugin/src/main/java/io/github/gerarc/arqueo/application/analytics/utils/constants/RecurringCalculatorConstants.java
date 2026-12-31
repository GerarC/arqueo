package io.github.gerarc.arqueo.application.analytics.utils.constants;

import io.github.gerarc.arqueo.application.analytics.utils.RecurringCalculator;

/** Constants of {@link RecurringCalculator}. */
public final class RecurringCalculatorConstants {

    private RecurringCalculatorConstants() {
    }

    /** How many days after the last movement the projection covers. */
    public static final int PROJECTION_DAYS = 360;

    /** Movements that come back more often than this many days are not projected (too noisy). */
    public static final int MIN_CADENCE_DAYS = 5;

    /** Movements that come back less often than this many days are not projected (too rare to trust). */
    public static final int MAX_CADENCE_DAYS = 65;

    /** Fewest visits that make a movement recurring: two never prove a rhythm. */
    public static final int MIN_OCCURRENCES = 3;

    /** A gap between two occurrences may differ this many percent from a whole multiple of the usual gap. */
    public static final int REGULARITY_TOLERANCE_PERCENT = 20;

    /** At least this percent of the gaps must keep the rhythm; an extra or an adjusted payment may break the others. */
    public static final int MIN_CONFORMING_PERCENT = 75;

    /** The most occurrences that may be missing in a row (a statement that is not imported) in the same cadence. */
    public static final int MAX_GAP_MULTIPLE = 3;

    /** Movements of one description this many days apart or less (a Friday and a Saturday) are one visit. */
    public static final int SAME_VISIT_DAYS = 1;

    /** An amount found alone among other movements of its description must come back this far apart, or it is chance. */
    public static final int SAME_AMOUNT_MIN_CADENCE_DAYS = 25;

    /** A movement not seen for more than this many times its usual gap before the last movement of the range has stopped. */
    public static final int STOPPED_AFTER_CADENCES = 3;

    /** Whatever the rhythm, a movement is not taken as stopped before this many days without it. */
    public static final int MIN_STOPPED_SILENCE_DAYS = 120;

    /** A charge that first appeared within these days, after older history, is new. */
    public static final int NEW_WINDOW_DAYS = 120;

    /** A price change below this percent is rounding or exchange noise. */
    public static final int PRICE_CHANGE_PERCENT = 5;

    /** Earlier charges that must agree before a later one counts as a price increase. */
    public static final int PRICE_BASE_VISITS = 2;
}
