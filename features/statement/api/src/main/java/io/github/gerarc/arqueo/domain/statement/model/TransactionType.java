package io.github.gerarc.arqueo.domain.statement.model;

/**
 * What a movement is, as far as the tax report and the financial profile need to tell. Parsers leave
 * {@link #UNCLASSIFIED}; editable rules assign the rest (phase 6).
 */
public enum TransactionType {
    PURCHASE,
    /** Cash taken out of an account (an ATM, a branch). */
    CASH_WITHDRAWAL,
    CARD_PAYMENT,
    INTERNAL_TRANSFER,
    THIRD_PARTY_TRANSFER,
    PAYROLL_INCOME,
    /** Any other money that comes in: a refund, a sale, a rental, fees for a service. */
    OTHER_INCOME,
    INTEREST,
    WITHHOLDING_TAX,
    FINANCIAL_TRANSACTION_TAX,
    MANAGEMENT_FEE,
    COMMISSION,
    CARD_INTEREST,
    /** Money a merchant or the bank gives back on a card: a reversal or a manual adjustment in the customer's favor. */
    CARD_REFUND,
    FUND_DEPOSIT,
    FUND_WITHDRAWAL,
    UNCLASSIFIED
}
