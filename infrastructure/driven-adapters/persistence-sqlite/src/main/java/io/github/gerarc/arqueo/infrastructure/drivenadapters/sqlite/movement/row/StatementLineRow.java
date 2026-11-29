package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.row;

/**
 * A line of a live statement joined with its movement, statement and document, as read; the balance
 * columns are null when the statement prints no balance on the line.
 */
public record StatementLineRow(
        String statementId,
        String documentId,
        String sha256,
        String periodFrom,
        int rowOrdinal,
        String movementId,
        String accountId,
        String bookingDate,
        String amount,
        String currency,
        String description,
        String balanceAfter,
        String balanceCurrency,
        int page,
        int line,
        String type,
        boolean internalTransfer,
        String categoryId) {
}
