package io.github.gerarc.arqueo.domain.analytics.model;

/** How a card cut was paid, judged with one rule for every institution. */
public enum CardPaymentOutcome {
    /** The whole amount asked, on time. */
    FULL,
    /** More than the minimum and less than the whole, on time. */
    PARTIAL,
    /** About the minimum, on time. */
    MINIMUM,
    /** The minimum was only reached after the due date. */
    LATE,
    /** The minimum was not reached before the next cut. */
    SHORT,
    NOTHING_DUE,
    /** The statement prints no due date: the payments are known, not whether they were on time. */
    NO_DUE_DATE,
    /** The statement that follows is not imported, or does not reach the due date yet. */
    UNKNOWN
}
