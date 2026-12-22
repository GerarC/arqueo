package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row;

/** A row of the {@code document} table, as stored. */
public record DocumentRow(String id, String sha256, String status, String parserId, int attempts,
        int parserRevision) {
}
