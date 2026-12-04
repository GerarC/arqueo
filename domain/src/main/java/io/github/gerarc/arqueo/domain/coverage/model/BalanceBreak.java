package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Two statements that follow each other day by day but do not chain: the closing balance of the first is
 * not the opening balance of the second.
 *
 * @param previousDocumentId document of the earlier statement
 * @param nextDocumentId     document of the later statement
 * @param previousTo         last day of the earlier statement
 * @param nextFrom           first day of the later statement (the day after {@code previousTo})
 * @param previousClosing    closing balance of the earlier statement
 * @param nextOpening        opening balance of the later statement
 */
public record BalanceBreak(
        UUID previousDocumentId,
        UUID nextDocumentId,
        LocalDate previousTo,
        LocalDate nextFrom,
        Money previousClosing,
        Money nextOpening) {

    public BalanceBreak {
        Objects.requireNonNull(previousDocumentId, "previousDocumentId");
        Objects.requireNonNull(nextDocumentId, "nextDocumentId");
        Objects.requireNonNull(previousTo, "previousTo");
        Objects.requireNonNull(nextFrom, "nextFrom");
        Objects.requireNonNull(previousClosing, "previousClosing");
        Objects.requireNonNull(nextOpening, "nextOpening");
    }
}
