package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

/**
 * What kind of movement a row is.
 */
public enum BancolombiaCardRowsKind {
    PURCHASE, PAYMENT, FEE, INTEREST, CREDIT_BALANCE_MOVED_OUT, CREDIT_BALANCE_MOVED_IN, CREDIT_BALANCE_REFUND, ADVANCE
}
