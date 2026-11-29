package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code movement} table, as stored. */
public record MovementRow(
        String id,
        String accountId,
        String bookingDate,
        String amount,
        String currency,
        String descriptionKey,
        int occurrence,
        String identityKey,
        String type) {
}
