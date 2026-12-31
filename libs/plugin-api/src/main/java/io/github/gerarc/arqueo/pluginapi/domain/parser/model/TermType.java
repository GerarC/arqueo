package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

/** A date or rate of a whole statement (contract 4). Rates are percent, effective annual. */
public enum TermType {
    /** Card: the last day to pay, as an ISO date. */
    DUE_DATE,
    /** Savings: a rate the account pays. */
    ACCOUNT_RATE,
    /** Fund: a return the fund reports; the detail names the window. */
    FUND_RETURN
}
