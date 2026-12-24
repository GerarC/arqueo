package io.github.gerarc.arqueo.domain.account.model;

/** The kind of product an account represents. */
public enum AccountKind {
    SAVINGS,
    CREDIT_CARD,
    INVESTMENT_FUND,
    BROKERAGE;

    public boolean isRevalued() {
        return this == INVESTMENT_FUND || this == BROKERAGE;
    }
}
