package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.time.LocalDate;

/**
 * One movement, with the value as the document prints it (a purchase positive, a payment negative).
 *
 * @param printed the value of the movement column
 * @param source  the line of the row
 */
public record BancolombiaCardRowsRow(BancolombiaCardRowsKind kind, LocalDate date, String description, Money printed, SourceRef source) {

    /**
     * True for the rows that move a credit balance between the ledgers of the card or give it back.
     */
    public boolean movesCreditBalance() {
        return kind == BancolombiaCardRowsKind.CREDIT_BALANCE_MOVED_OUT || kind == BancolombiaCardRowsKind.CREDIT_BALANCE_MOVED_IN
                || kind == BancolombiaCardRowsKind.CREDIT_BALANCE_REFUND;
    }
}
