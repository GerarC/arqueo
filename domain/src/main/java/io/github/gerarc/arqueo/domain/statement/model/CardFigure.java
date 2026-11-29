package io.github.gerarc.arqueo.domain.statement.model;

/**
 * The summary figures a credit card statement can print (ADR 0024). Each format fills only the ones it prints;
 * values are kept as printed, with the printed sign.
 */
public enum CardFigure {
    NEW_CHARGES,
    INTEREST,
    CASH_ADVANCE_FEES,
    SERVICE_FEES,
    CURRENCY_CONVERSION_CHARGES,
    MANAGEMENT_FEE,
    PAYMENTS,
    REFUNDS_AND_ADJUSTMENTS,
    MINIMUM_PAYMENT,
    REMAINING_DEBT,
    TOTAL_DEBT,
    PREVIOUS_BALANCE,
    CREDIT_LIMIT,
    USED_CREDIT,
    AVAILABLE_CREDIT,
    LATE_INTEREST,
    CURRENT_INTEREST,
    ADVANCES,
    OTHER_CHARGES,
    CREDIT_BALANCE,
    PRINTED_DEBT,
    TOTAL_PAYMENT
}
