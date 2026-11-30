package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

/** What a movement does to the investor's units. */
public enum BancolombiaFundRowsKind {
    /** Money in, units bought. */
    DEPOSIT,
    /** Money out, units redeemed. */
    WITHDRAWAL,
    /** Withholding tax, paid by redeeming units. */
    WITHHOLDING
}
