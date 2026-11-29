package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row;

/** A movement that may be paired, as stored. */
public record TransferCandidateRow(String movementId, String accountId, String bookingDate, String amount,
        String currency, String descriptionKey) {
}
