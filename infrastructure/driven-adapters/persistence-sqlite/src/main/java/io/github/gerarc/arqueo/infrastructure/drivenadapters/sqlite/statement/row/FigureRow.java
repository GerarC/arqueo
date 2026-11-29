package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code statement_figure} table, as stored. */
public record FigureRow(String id, String statementId, String name, String amount, String currency, int page, int line) {
}
