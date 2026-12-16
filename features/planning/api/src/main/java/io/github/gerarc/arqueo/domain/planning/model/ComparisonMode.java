package io.github.gerarc.arqueo.domain.planning.model;

/** Which period the chosen range is compared with. */
public enum ComparisonMode {
    /** The range of the same length that ends the day before the chosen one starts. */
    PREVIOUS_PERIOD,
    /** The same days one year earlier. */
    SAME_PERIOD_LAST_YEAR
}
