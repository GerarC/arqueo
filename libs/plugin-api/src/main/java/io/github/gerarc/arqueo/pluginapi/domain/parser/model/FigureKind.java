package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

/**
 * The figures every institution's statements are translated to (contract 4). Money that comes to the user is positive;
 * charges, interest charged and taxes are negative. Limits and payments asked are plain amounts.
 */
public enum FigureKind {
    /** Savings: interest the bank pays at a rate it announces. */
    INTEREST_EARNED,
    /** Savings: average balance of the period, as printed. */
    AVERAGE_BALANCE,
    /** Fund: what the investment gained or lost; it can be negative. */
    INVESTMENT_RETURN,
    /** Card: interest charged. */
    INTEREST_CHARGED,
    /** Savings and card: fees. */
    FEE_CHARGED,
    /** Savings and fund: taxes and withholding. */
    TAX,
    /** Card: the credit limit. */
    CREDIT_LIMIT,
    /** Card: the credit still available. */
    CREDIT_AVAILABLE,
    /** Card: the least that has to be paid. */
    MINIMUM_PAYMENT,
    /** Card: the payment that clears the statement. */
    TOTAL_PAYMENT
}
