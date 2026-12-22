package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import java.util.regex.Pattern;

/** Columns and labels of the extra data of both card layouts, as found in real statements. */
public final class BancolombiaCardExtrasConstants {

    private BancolombiaCardExtrasConstants() {
    }

    public static final double NEWER_PENDING_MIN_X = 500.0;
    public static final double NEWER_MONTHLY_MIN_X = 420.0;
    public static final double NEWER_ANNUAL_MIN_X = 462.0;
    public static final double NEWER_RATES_MAX_X = 510.0;
    public static final double LEGACY_MONTHLY_MIN_X = 340.0;
    public static final double LEGACY_ANNUAL_MIN_X = 376.0;
    public static final double LEGACY_RATES_MAX_X = 440.0;
    public static final double LEGACY_PENDING_MIN_X = 500.0;
    public static final double LEGACY_PENDING_MAX_X = 558.0;
    public static final int LEGACY_COUPON_WORDS = 5;
    public static final Pattern RATE_VALUE = Pattern.compile("\\d+[.,]\\d+");
    public static final Pattern DIGITS = Pattern.compile("\\d{1,4}");
    /** "Pagar antes de", the label of the due date in the newer layout. */
    public static final String DUE_LABEL = "Pagar antes de";
    public static final String DUE_LABEL_FIRST_WORD = "Pagar";
    public static final double DUE_LEFT = 20.0;
    public static final double DUE_RIGHT = 110.0;
    public static final double DUE_MAX_BELOW = 35.0;
}
