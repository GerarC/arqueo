package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model;

/** A live movement the rules may classify, joined with its account. */
public record CandidateRow(String movementId, String accountKind, String institution, String amount,
        String descriptionKey, String bookingDate, String description) {
}
