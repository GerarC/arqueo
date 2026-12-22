package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code statement_term} table. */
public record TermRow(String statementId, String kind, String detail, String value, int page, int line) {
}
