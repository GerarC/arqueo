package io.github.gerarc.arqueo.application.planning.utils.constants;

/** Constants of the period comparison. */
public final class PeriodComparisonConstants {

    /** Decimals of a ratio (0.2500 is +25 %). */
    public static final int RATIO_SCALE = 4;

    /** Days without movements at the end of a period that still count as part of it. */
    public static final int QUIET_DAYS = 10;

    private PeriodComparisonConstants() {
    }
}
