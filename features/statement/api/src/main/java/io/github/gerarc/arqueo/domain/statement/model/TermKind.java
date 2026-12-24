package io.github.gerarc.arqueo.domain.statement.model;

/** The non-money data of a statement as a whole. */
public enum TermKind {
    /** The last day to pay, as an ISO date. */
    DUE_DATE,
    /** A rate the account pays, percent effective annual. */
    ACCOUNT_RATE,
    /** A return a fund reports, percent effective annual; the detail names the window. */
    FUND_RETURN
}
