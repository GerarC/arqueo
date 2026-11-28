package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A statement joined with its document and account, as read. */
public record StatementHeadRow(
        String statementId,
        String documentId,
        String sha256,
        String parserId,
        String kind,
        String periodFrom,
        String periodTo,
        String reconciliation,
        AccountRow account) {
}
