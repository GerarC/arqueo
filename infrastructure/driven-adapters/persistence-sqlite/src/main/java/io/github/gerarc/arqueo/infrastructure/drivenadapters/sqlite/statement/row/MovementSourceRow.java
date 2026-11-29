package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code movement_source} table, as stored; the balance columns are null when absent. */
public record MovementSourceRow(
        String id,
        String movementId,
        String statementId,
        int rowOrdinal,
        int page,
        int line,
        String description,
        String balanceAfter,
        String balanceCurrency) {
}
