package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code statement} table, as stored. */
public record StatementRow(
        String id,
        String documentId,
        int ordinal,
        String accountId,
        String kind,
        String parserId,
        String periodFrom,
        String periodTo,
        String reconciliation) {
}
