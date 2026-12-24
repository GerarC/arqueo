package io.github.gerarc.arqueo.domain.shared.model;

/**
 * The concepts every institution's statements are translated to. Money is signed from the user's side: what comes to
 * the user is positive, charges and taxes are negative. The card terms (limit, available credit, payments asked) are
 * plain magnitudes.
 */
public enum FactKind {
    /** Interest a bank pays at a rate it announces. */
    INTEREST_EARNED,
    /** The average balance of the period, as the bank prints it. */
    AVERAGE_BALANCE,
    /** What an investment gained or lost; it can be negative. */
    INVESTMENT_RETURN,
    INTEREST_CHARGED,
    FEE_CHARGED,
    TAX,
    CREDIT_LIMIT,
    CREDIT_AVAILABLE,
    MINIMUM_PAYMENT,
    TOTAL_PAYMENT
}
