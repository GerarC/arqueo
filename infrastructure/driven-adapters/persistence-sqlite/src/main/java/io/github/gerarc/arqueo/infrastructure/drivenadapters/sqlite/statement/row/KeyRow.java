package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** The key columns of a movement, as read. */
public record KeyRow(String bookingDate, String amount, String currency, String descriptionKey, int occurrence) {
}
