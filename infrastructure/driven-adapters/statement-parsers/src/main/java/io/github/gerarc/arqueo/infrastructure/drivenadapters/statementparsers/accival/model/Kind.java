package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

/** What a movement does to the investor's units. */
public enum Kind {
    /** Money in, units bought (CONSTITUCIO..., ADICION). */
    DEPOSIT,
    /** Money out, units redeemed (CANCELACION). */
    WITHDRAWAL,
    /** Withholding tax, paid by redeeming units (RTE/FTE). */
    WITHHOLDING
}
