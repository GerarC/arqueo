package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code account} table, as stored. */
public record AccountRow(String id, String institutionCode, String kind, String last4, String numberHash) {
}
