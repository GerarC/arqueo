package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model;

/** A live movement whose effective type is unclassified; the description is the primary source's. */
public record UnclassifiedRow(String movementId, String accountId, String bookingDate, String amount,
        String currency, String description, String accountKind, String institution) {
}
