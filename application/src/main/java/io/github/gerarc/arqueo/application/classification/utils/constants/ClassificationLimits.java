package io.github.gerarc.arqueo.application.classification.utils.constants;

/** Limits that keep user rules and categories small and safe. */
public final class ClassificationLimits {

    /** Longest pattern of a rule. */
    public static final int MAX_PATTERN_LENGTH = 200;
    /** Longest institution code of a rule filter. */
    public static final int MAX_INSTITUTION_LENGTH = 40;
    /** Longest name of a user-created category. */
    public static final int MAX_CATEGORY_NAME_LENGTH = 60;
    /** A regular expression only looks at this many characters of a description. */
    public static final int MAX_MATCHED_TEXT_LENGTH = 500;
    /** Time one regular expression may spend on one description before it counts as not matching. */
    public static final long REGEX_BUDGET_NANOS = 20_000_000L;

    /** First valid day of the month in a rule condition. */
    public static final int MIN_DAY_OF_MONTH = 1;
    /** Last valid day of the month in a rule condition. */
    public static final int MAX_DAY_OF_MONTH = 31;

    private ClassificationLimits() {
    }
}
