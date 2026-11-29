package io.github.gerarc.arqueo.domain.statement.model;

/**
 * The summary lines of a portfolio snapshot (ADR 0025): the assets, the liabilities and the total, as the document
 * prints them. Every figure is required, even when it is zero.
 */
public enum PortfolioFigure {
    CASH,
    EQUITY,
    FIXED_INCOME,
    ACTIVE_REPOS,
    ACTIVE_SIMULTANEOUS,
    COLLECTIVE_FUNDS,
    EQUITY_COLLATERAL,
    FIXED_INCOME_COLLATERAL,
    TOTAL_ASSETS,
    PASSIVE_REPOS,
    PASSIVE_SIMULTANEOUS,
    TOTAL_LIABILITIES,
    TOTAL_PORTFOLIO
}
